package co.edu.uniajc.pathmind.recommendation;

import co.edu.uniajc.pathmind.catalog.Area;
import co.edu.uniajc.pathmind.profile.Dimension;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "recommendation_rules")
public class Rule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "area_id") private Area area;
    @Enumerated(EnumType.STRING) private Dimension dimension;
    private BigDecimal weight;
    private int version;
    private boolean active;

    protected Rule() { }
    public Rule(Area area, Dimension dimension, BigDecimal weight, int version) {
        this.area = area;
        this.dimension = dimension;
        this.weight = weight;
        this.version = version;
        this.active = true;
    }
    public Long getId() { return id; }
    public Area getArea() { return area; }
    public Dimension getDimension() { return dimension; }
    public BigDecimal getWeight() { return weight; }
    public int getVersion() { return version; }
    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
}
