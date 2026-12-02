package co.edu.uniajc.pathmind.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "universities")
public class University {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    private String city;
    @Enumerated(EnumType.STRING) private UniversityType type;

    protected University() { }
    public University(String name, String city, UniversityType type) {
        this.name = name;
        this.city = city;
        this.type = type;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public UniversityType getType() { return type; }
}
