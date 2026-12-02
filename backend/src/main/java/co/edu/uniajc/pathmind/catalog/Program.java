package co.edu.uniajc.pathmind.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "programs")
public class Program {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    @ManyToOne @JoinColumn(name = "university_id") private University university;
    @ManyToOne @JoinColumn(name = "area_id") private Area area;
    @Enumerated(EnumType.STRING) private Modality modality;
    private int semesters;
    private BigDecimal semesterCost;
    private String source;
    private boolean active = true;

    public Program() { }

    public void update(String name, University university, Area area, Modality modality, int semesters,
                       BigDecimal semesterCost, String source) {
        this.name = name;
        this.university = university;
        this.area = area;
        this.modality = modality;
        this.semesters = semesters;
        this.semesterCost = semesterCost;
        this.source = source;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public University getUniversity() { return university; }
    public Area getArea() { return area; }
    public Modality getModality() { return modality; }
    public int getSemesters() { return semesters; }
    public BigDecimal getSemesterCost() { return semesterCost; }
    public String getSource() { return source; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { active = v; }
}
