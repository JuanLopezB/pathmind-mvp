package co.edu.uniajc.pathmind.config;

import co.edu.uniajc.pathmind.security.AesCipher;
import co.edu.uniajc.pathmind.user.AccountStatus;
import co.edu.uniajc.pathmind.user.Role;
import co.edu.uniajc.pathmind.user.User;
import co.edu.uniajc.pathmind.user.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

    @Bean
    Clock clock() { return Clock.systemDefaultZone(); }

    /** Cuentas de prueba: solo existen en el perfil de demostracion. */
    @Bean
    @ConditionalOnProperty(name = "pathmind.demo", havingValue = "true")
    ApplicationRunner demoUsers(UserRepository users, PasswordEncoder encoder, AesCipher cipher) {
        return args -> {
            create(users, encoder, cipher, "Administrador Demo", "admin@pathmind.test", "Admin2026*", Role.ADMIN);
            create(users, encoder, cipher, "Orientadora Demo", "orientador@pathmind.test", "Orienta2026*", Role.COUNSELOR);
            create(users, encoder, cipher, "Estudiante Demo", "estudiante@pathmind.test", "Estudia2026*", Role.STUDENT);
        };
    }

    private void create(UserRepository users, PasswordEncoder encoder, AesCipher cipher,
                        String name, String email, String password, Role role) {
        if (users.existsByEmail(email)) return;
        User user = new User(name, email, encoder.encode(password), role, AccountStatus.ACTIVE);
        if (role == Role.STUDENT) {
            user.setBirthDate(cipher.encrypt(LocalDate.of(2007, 3, 15).toString()));
            user.setGrade(11);
            user.setInstitution("IEO Demo");
        }
        users.save(user);
    }
}
