package co.edu.uniajc.pathmind.profile;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

@Entity
@Table(name = "riasec_results")
public class RiasecResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private int realistic, investigative, artistic, social, enterprising, conventional;
    private LocalDateTime calculatedAt;

    protected RiasecResult() { }
    public RiasecResult(Long userId) { this.userId = userId; }

    public void apply(Map<Dimension, Integer> s, LocalDateTime when) {
        realistic = s.get(Dimension.REALISTIC);
        investigative = s.get(Dimension.INVESTIGATIVE);
        artistic = s.get(Dimension.ARTISTIC);
        social = s.get(Dimension.SOCIAL);
        enterprising = s.get(Dimension.ENTERPRISING);
        conventional = s.get(Dimension.CONVENTIONAL);
        calculatedAt = when;
    }

    public Map<Dimension, Integer> scores() {
        Map<Dimension, Integer> m = new EnumMap<>(Dimension.class);
        m.put(Dimension.REALISTIC, realistic);
        m.put(Dimension.INVESTIGATIVE, investigative);
        m.put(Dimension.ARTISTIC, artistic);
        m.put(Dimension.SOCIAL, social);
        m.put(Dimension.ENTERPRISING, enterprising);
        m.put(Dimension.CONVENTIONAL, conventional);
        return m;
    }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
}
