package co.edu.uniajc.pathmind.user;

import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.security.AesCipher;
import co.edu.uniajc.pathmind.security.JwtService;
import co.edu.uniajc.pathmind.security.TokenHasher;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository users;
    private final ConsentRepository consents;
    private final PasswordResetTokenRepository resets;
    private final PasswordEncoder encoder;
    private final AesCipher cipher;
    private final JwtService jwt;
    private final Notifier notifier;
    private final Clock clock;
    private final String baseUrl;

    public AuthService(UserRepository users, ConsentRepository consents, PasswordResetTokenRepository resets,
                       PasswordEncoder encoder, AesCipher cipher, JwtService jwt, Notifier notifier, Clock clock,
                       @Value("${pathmind.base-url}") String baseUrl) {
        this.users = users;
        this.consents = consents;
        this.resets = resets;
        this.encoder = encoder;
        this.cipher = cipher;
        this.jwt = jwt;
        this.notifier = notifier;
        this.clock = clock;
        this.baseUrl = baseUrl;
    }

    public User register(RegistrationForm form) {
        String email = normalize(form.getEmail());
        if (users.existsByEmail(email)) throw new BusinessException("Ya existe una cuenta con ese correo");
        if (!AccountPolicy.isStrongPassword(form.getPassword())) {
            throw new BusinessException("La contraseña debe tener mínimo 8 caracteres, con letras y números");
        }
        if (!form.isPrivacyAccepted()) throw new BusinessException("Debes aceptar la política de privacidad");
        LocalDate birth = form.getBirthDate();
        boolean minor;
        try {
            minor = AccountPolicy.requiresConsent(birth, LocalDate.now(clock));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("La fecha de nacimiento no es válida");
        }
        if (minor && (blank(form.getGuardianName()) || blank(form.getGuardianEmail()))) {
            throw new BusinessException("Por ser menor de edad, registra el nombre y correo de tu representante legal");
        }
        if (minor && email.equals(normalize(form.getGuardianEmail()))) {
            throw new BusinessException("El correo del representante debe ser distinto al del estudiante");
        }

        // El registro publico siempre crea estudiantes: el rol no se recibe del formulario.
        User user = new User(form.getFullName().trim(), email, encoder.encode(form.getPassword()), Role.STUDENT,
                minor ? AccountStatus.PENDING_CONSENT : AccountStatus.ACTIVE);
        user.setBirthDate(cipher.encrypt(birth.toString()));
        user.setGrade(form.getGrade());
        user.setInstitution(form.getInstitution());
        user.setPrivacyAcceptedAt(LocalDateTime.now(clock));
        users.save(user);

        if (minor) {
            String token = TokenHasher.newToken();
            consents.save(new Consent(user, form.getGuardianName().trim(),
                    cipher.encrypt(normalize(form.getGuardianEmail())), TokenHasher.sha256(token), LocalDateTime.now(clock)));
            notifier.send(normalize(form.getGuardianEmail()), "Autorización de tratamiento de datos",
                    baseUrl + "/consentimiento?token=" + token);
        }
        return user;
    }

    @Transactional(readOnly = true)
    public String login(String email, String password) {
        User user = users.findByEmail(normalize(email)).orElse(null);
        // Mismo mensaje si el correo no existe o la clave es incorrecta.
        if (user == null || password == null || !encoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("Correo o contraseña incorrectos");
        }
        if (user.getStatus() == AccountStatus.PENDING_CONSENT) {
            throw new BusinessException("Tu cuenta espera la autorización de tu representante legal");
        }
        if (user.getStatus() == AccountStatus.BLOCKED) {
            throw new BusinessException("La cuenta no tiene autorización para ingresar");
        }
        return jwt.create(user.getId(), user.getEmail(), user.getRole().name());
    }

    @Transactional(readOnly = true)
    public Consent pendingConsent(String token) {
        return consents.findByTokenHash(TokenHasher.sha256(token == null ? "" : token))
                .filter(c -> c.getStatus() == Consent.Status.PENDING)
                .filter(c -> LocalDateTime.now(clock).isBefore(c.getExpiresAt()))
                .orElseThrow(() -> new BusinessException("El enlace de autorización no es válido o ya fue usado"));
    }

    public void decideConsent(String token, boolean approved) {
        Consent consent = pendingConsent(token);
        consent.decide(approved ? Consent.Status.APPROVED : Consent.Status.REJECTED, "ENLACE_WEB",
                LocalDateTime.now(clock));
        consent.getUser().setStatus(approved ? AccountStatus.ACTIVE : AccountStatus.BLOCKED);
    }

    /** No revela si el correo existe. */
    public void requestPasswordReset(String email) {
        users.findByEmail(normalize(email)).ifPresent(user -> {
            String token = TokenHasher.newToken();
            resets.save(new PasswordResetToken(user, TokenHasher.sha256(token),
                    LocalDateTime.now(clock).plusMinutes(30)));
            notifier.send(user.getEmail(), "Recuperación de contraseña", baseUrl + "/restablecer?token=" + token);
        });
    }

    public void resetPassword(String token, String newPassword) {
        PasswordResetToken reset = resets.findByTokenHash(TokenHasher.sha256(token == null ? "" : token))
                .filter(t -> t.isUsable(LocalDateTime.now(clock)))
                .orElseThrow(() -> new BusinessException("El enlace de recuperación no es válido o expiró"));
        if (!AccountPolicy.isStrongPassword(newPassword)) {
            throw new BusinessException("La contraseña debe tener mínimo 8 caracteres, con letras y números");
        }
        reset.getUser().setPasswordHash(encoder.encode(newPassword));
        reset.markUsed();
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }
}
