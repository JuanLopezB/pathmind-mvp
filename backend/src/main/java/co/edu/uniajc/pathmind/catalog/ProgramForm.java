package co.edu.uniajc.pathmind.catalog;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProgramForm {
    private Long id;
    @NotBlank(message = "El nombre es obligatorio") @Size(max = 200) private String name;
    @NotNull(message = "Selecciona la institución") private Long universityId;
    @NotNull(message = "Selecciona el área") private Long areaId;
    @NotNull(message = "Selecciona la modalidad") private Modality modality;
    @NotNull(message = "Indica la duración") @Min(value = 1, message = "Mínimo 1 semestre") @Max(value = 14, message = "Máximo 14 semestres") private Integer semesters;
    @NotNull(message = "Indica el costo") @DecimalMin(value = "0", message = "El costo no puede ser negativo") @Digits(integer = 10, fraction = 2) private BigDecimal semesterCost;
    @NotBlank(message = "La fuente es obligatoria (RN-06)") @Size(max = 300) private String source;

    public static ProgramForm of(Program p) {
        ProgramForm f = new ProgramForm();
        f.id = p.getId();
        f.name = p.getName();
        f.universityId = p.getUniversity().getId();
        f.areaId = p.getArea().getId();
        f.modality = p.getModality();
        f.semesters = p.getSemesters();
        f.semesterCost = p.getSemesterCost();
        f.source = p.getSource();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long v) { id = v; }
    public String getName() { return name; }
    public void setName(String v) { name = v; }
    public Long getUniversityId() { return universityId; }
    public void setUniversityId(Long v) { universityId = v; }
    public Long getAreaId() { return areaId; }
    public void setAreaId(Long v) { areaId = v; }
    public Modality getModality() { return modality; }
    public void setModality(Modality v) { modality = v; }
    public Integer getSemesters() { return semesters; }
    public void setSemesters(Integer v) { semesters = v; }
    public BigDecimal getSemesterCost() { return semesterCost; }
    public void setSemesterCost(BigDecimal v) { semesterCost = v; }
    public String getSource() { return source; }
    public void setSource(String v) { source = v; }
}
