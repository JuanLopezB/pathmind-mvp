package co.edu.uniajc.pathmind.profile;

import co.edu.uniajc.pathmind.catalog.Modality;
import co.edu.uniajc.pathmind.catalog.UniversityType;
import jakarta.persistence.*;

@Entity
@Table(name = "preferences")
public class Preference {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    @Enumerated(EnumType.STRING) private Modality modality;
    private String city;
    @Enumerated(EnumType.STRING) private UniversityType funding;

    protected Preference() { }
    public Preference(Long userId) { this.userId = userId; }

    public void apply(Modality modality, String city, UniversityType funding) {
        this.modality = modality;
        this.city = city;
        this.funding = funding;
    }
    public Modality getModality() { return modality; }
    public String getCity() { return city; }
    public UniversityType getFunding() { return funding; }
}
