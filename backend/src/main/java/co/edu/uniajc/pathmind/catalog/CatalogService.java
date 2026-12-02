package co.edu.uniajc.pathmind.catalog;

import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.common.NotFoundException;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CatalogService {
    private final AreaRepository areas;
    private final UniversityRepository universities;
    private final ProgramRepository programs;

    public CatalogService(AreaRepository areas, UniversityRepository universities, ProgramRepository programs) {
        this.areas = areas;
        this.universities = universities;
        this.programs = programs;
    }

    @Transactional(readOnly = true)
    public List<Area> areas() { return areas.findAllByOrderByName(); }

    @Transactional(readOnly = true)
    public List<University> universities() { return universities.findAllByOrderByName(); }

    @Transactional(readOnly = true)
    public List<Program> search(String text, Long areaId, Modality modality, boolean includeInactive) {
        String term = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return programs.search("%" + term + "%", areaId, modality, includeInactive);
    }

    @Transactional(readOnly = true)
    public Program program(Long id) {
        return programs.findById(id).orElseThrow(() -> new NotFoundException("Programa no encontrado"));
    }

    /** HU-15: la comparacion requiere dos programas distintos. */
    @Transactional(readOnly = true)
    public List<Program> compare(List<Long> ids) {
        if (ids == null || ids.stream().distinct().count() != 2 || ids.size() != 2) {
            throw new BusinessException("Selecciona exactamente dos programas para comparar");
        }
        return ids.stream().map(this::program).toList();
    }

    public void saveArea(Long id, String name, String description) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new BusinessException("El nombre del área es obligatorio (máximo 100 caracteres)");
        }
        if (description != null && description.length() > 400) throw new BusinessException("La descripción es muy larga");
        areas.findByNameIgnoreCase(name.trim()).filter(a -> !a.getId().equals(id)).ifPresent(a -> {
            throw new BusinessException("Ya existe un área con ese nombre");
        });
        if (id == null) {
            areas.save(new Area(name.trim(), description));
        } else {
            Area area = areas.findById(id).orElseThrow(() -> new NotFoundException("Área no encontrada"));
            area.setName(name.trim());
            area.setDescription(description);
        }
    }

    public void createUniversity(String name, String city, UniversityType type) {
        if (name == null || name.isBlank() || name.length() > 150 || city == null || city.isBlank() || city.length() > 80) {
            throw new BusinessException("Nombre y ciudad de la institución son obligatorios");
        }
        if (universities.existsByNameIgnoreCase(name.trim())) throw new BusinessException("Esa institución ya existe");
        universities.save(new University(name.trim(), city.trim(), type));
    }

    public Program saveProgram(ProgramForm form) {
        Program program = form.getId() == null ? new Program() : program(form.getId());
        program.update(form.getName().trim(),
                universities.findById(form.getUniversityId()).orElseThrow(() -> new NotFoundException("Institución no encontrada")),
                areas.findById(form.getAreaId()).orElseThrow(() -> new NotFoundException("Área no encontrada")),
                form.getModality(), form.getSemesters(), form.getSemesterCost(), form.getSource().trim());
        return programs.save(program);
    }

    /** No se borra: se desactiva para conservar la trazabilidad. */
    public void toggleProgram(Long id) {
        Program p = program(id);
        p.setActive(!p.isActive());
    }
}
