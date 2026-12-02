package co.edu.uniajc.pathmind.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgramRepository extends JpaRepository<Program, Long> {
    /** JOIN de programas con universidad y area; los filtros vacios no restringen. */
    @Query("""
        select p from Program p join fetch p.university u join fetch p.area a
        where (:includeInactive = true or p.active = true)
          and lower(p.name) like :name
          and (:areaId is null or a.id = :areaId)
          and (:modality is null or p.modality = :modality)
        order by p.name
        """)
    List<Program> search(@Param("name") String namePattern, @Param("areaId") Long areaId,
                         @Param("modality") Modality modality, @Param("includeInactive") boolean includeInactive);

    List<Program> findByActiveTrue();
}
