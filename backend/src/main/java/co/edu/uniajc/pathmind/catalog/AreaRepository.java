package co.edu.uniajc.pathmind.catalog;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaRepository extends JpaRepository<Area, Long> {
    List<Area> findAllByOrderByName();
    Optional<Area> findByNameIgnoreCase(String name);
}
