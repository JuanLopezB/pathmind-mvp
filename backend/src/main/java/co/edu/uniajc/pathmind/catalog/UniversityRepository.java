package co.edu.uniajc.pathmind.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversityRepository extends JpaRepository<University, Long> {
    List<University> findAllByOrderByName();
    boolean existsByNameIgnoreCase(String name);
}
