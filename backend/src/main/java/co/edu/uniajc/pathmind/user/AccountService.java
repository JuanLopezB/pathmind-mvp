package co.edu.uniajc.pathmind.user;

import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.common.NotFoundException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Derechos del titular (HU-22) y gestion de roles (HU-05). */
@Service
@Transactional
public class AccountService {
    private final UserRepository users;
    private final ConsentRepository consents;
    private final Clock clock;

    public AccountService(UserRepository users, ConsentRepository consents, Clock clock) {
        this.users = users;
        this.consents = consents;
        this.clock = clock;
    }

    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
    }

    public void update(Long id, String fullName, String institution, Integer grade) {
        if (fullName == null || fullName.isBlank() || fullName.length() > 150) {
            throw new BusinessException("El nombre es obligatorio (máximo 150 caracteres)");
        }
        if (institution != null && institution.length() > 150) throw new BusinessException("La institución es muy larga");
        if (grade == null || grade < 10 || grade > 11) throw new BusinessException("El grado debe ser 10 u 11");
        User user = get(id);
        user.setFullName(fullName.trim());
        user.setInstitution(institution);
        user.setGrade(grade);
    }

    /** Revocar bloquea el acceso; el registro de consentimiento queda como trazabilidad. */
    public void revoke(Long id) {
        User user = get(id);
        user.setStatus(AccountStatus.BLOCKED);
        consents.findByUserIdOrderByRequestedAtDesc(id).stream()
                .filter(c -> c.getStatus() == Consent.Status.APPROVED)
                .forEach(c -> c.decide(Consent.Status.REVOKED, "CUENTA_ESTUDIANTE", LocalDateTime.now(clock)));
    }

    /** Suprime la cuenta; la base elimina en cascada sus datos asociados. */
    public void delete(Long id) { users.delete(get(id)); }

    @Transactional(readOnly = true)
    public List<User> search(String query) {
        String q = query == null ? "" : query.trim();
        return users.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByFullName(q, q);
    }

    public void changeRole(Long adminId, Long userId, Role role) {
        if (adminId.equals(userId)) throw new BusinessException("No puedes cambiar tu propio rol");
        get(userId).setRole(role);
    }
}
