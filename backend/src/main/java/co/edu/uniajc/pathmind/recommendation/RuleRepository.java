package co.edu.uniajc.pathmind.recommendation;

import co.edu.uniajc.pathmind.profile.Dimension;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleRepository extends JpaRepository<Rule, Long> {
    List<Rule> findByActiveTrue();
    List<Rule> findByAreaIdAndDimensionOrderByVersionDesc(Long areaId, Dimension dimension);
    List<Rule> findAllByOrderByAreaNameAscDimensionAscVersionDesc();
}
