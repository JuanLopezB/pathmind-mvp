package co.edu.uniajc.pathmind.profile;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiasecResultRepository extends JpaRepository<RiasecResult, Long> {
    Optional<RiasecResult> findByUserId(Long userId);
}
