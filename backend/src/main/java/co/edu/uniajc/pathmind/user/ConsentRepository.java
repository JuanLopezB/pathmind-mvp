package co.edu.uniajc.pathmind.user;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsentRepository extends JpaRepository<Consent, Long> {
    Optional<Consent> findByTokenHash(String tokenHash);
    List<Consent> findByUserIdOrderByRequestedAtDesc(Long userId);
}
