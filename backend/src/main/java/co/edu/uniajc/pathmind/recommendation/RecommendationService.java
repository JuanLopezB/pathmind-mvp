package co.edu.uniajc.pathmind.recommendation;

import co.edu.uniajc.pathmind.catalog.Area;
import co.edu.uniajc.pathmind.catalog.AreaRepository;
import co.edu.uniajc.pathmind.catalog.Program;
import co.edu.uniajc.pathmind.catalog.ProgramRepository;
import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.common.NotFoundException;
import co.edu.uniajc.pathmind.profile.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RecommendationService {
    private final RuleRepository rules;
    private final ProgramRepository programs;
    private final AreaRepository areas;
    private final RiasecResultRepository results;
    private final PreferenceRepository preferences;

    public RecommendationService(RuleRepository rules, ProgramRepository programs, AreaRepository areas,
                                 RiasecResultRepository results, PreferenceRepository preferences) {
        this.rules = rules;
        this.programs = programs;
        this.areas = areas;
        this.results = results;
        this.preferences = preferences;
    }

    /** HU-13: ordena por afinidad; las preferencias solo desempatan, no alteran el puntaje. */
    @Transactional(readOnly = true)
    public List<Recommendation> recommend(Long userId) {
        RiasecResult result = results.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Completa el cuestionario para recibir recomendaciones"));
        Preference preference = preferences.findByUserId(userId).orElse(null);
        Map<Long, Map<Dimension, Double>> weights = rules.findByActiveTrue().stream()
                .collect(Collectors.groupingBy(r -> r.getArea().getId(),
                        Collectors.toMap(Rule::getDimension, r -> r.getWeight().doubleValue(),
                                (a, b) -> b, () -> new EnumMap<>(Dimension.class))));
        Map<Dimension, Integer> scores = result.scores();
        return programs.findByActiveTrue().stream()
                .filter(p -> weights.containsKey(p.getArea().getId()))
                .map(p -> build(p, scores, weights.get(p.getArea().getId()), preference))
                .sorted(Comparator.comparingInt(Recommendation::affinity).reversed()
                        .thenComparing(r -> r.matches().size(), Comparator.reverseOrder())
                        .thenComparing(r -> r.program().getName()))
                .toList();
    }

    private Recommendation build(Program p, Map<Dimension, Integer> scores, Map<Dimension, Double> weights,
                                 Preference preference) {
        var affinity = AffinityCalculator.calculate(scores, weights);
        List<String> matches = new ArrayList<>();
        if (preference != null) {
            if (preference.getModality() == p.getModality()) matches.add("Modalidad");
            if (preference.getCity() != null && preference.getCity().equalsIgnoreCase(p.getUniversity().getCity())) matches.add("Ciudad");
            if (preference.getFunding() == p.getUniversity().getType()) matches.add("Financiamiento");
        }
        return new Recommendation(p, affinity.value(), List.copyOf(matches), explain(p, affinity));
    }

    /** HU-14 / RN-04: toda recomendacion explica de donde sale el puntaje. */
    private String explain(Program p, AffinityCalculator.Affinity affinity) {
        String detail = affinity.contributions().stream().limit(2)
                .map(c -> "%s (tu puntaje %d, peso %d%%)".formatted(c.dimension().getLabel(), c.score(),
                        Math.round(c.weight() * 100)))
                .collect(Collectors.joining(" y "));
        return "Pertenece al área %s. Lo que más aporta a tu afinidad es: %s.".formatted(p.getArea().getName(), detail);
    }

    @Transactional(readOnly = true)
    public List<Rule> allRules() { return rules.findAllByOrderByAreaNameAscDimensionAscVersionDesc(); }

    /** HU-11: cambiar una regla crea una version nueva y conserva la anterior (auditable). */
    public void saveRule(Long areaId, Dimension dimension, BigDecimal weight) {
        if (weight == null || weight.setScale(2, RoundingMode.HALF_UP).signum() <= 0 || weight.compareTo(BigDecimal.ONE) > 0) {
            throw new BusinessException("El peso debe estar entre 0.01 y 1.00");
        }
        Area area = areas.findById(areaId).orElseThrow(() -> new NotFoundException("Área no encontrada"));
        List<Rule> history = rules.findByAreaIdAndDimensionOrderByVersionDesc(areaId, dimension);
        history.forEach(Rule::deactivate);
        int version = history.isEmpty() ? 1 : history.get(0).getVersion() + 1;
        rules.save(new Rule(area, dimension, weight.setScale(2, RoundingMode.HALF_UP), version));
    }

    public void deactivateRule(Long id) {
        rules.findById(id).orElseThrow(() -> new NotFoundException("Regla no encontrada")).deactivate();
    }
}
