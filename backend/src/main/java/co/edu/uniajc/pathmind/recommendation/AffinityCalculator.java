package co.edu.uniajc.pathmind.recommendation;

import co.edu.uniajc.pathmind.profile.Dimension;
import java.util.*;

/** Suma ponderada explicable (HU-12): afinidad = suma(peso x puntaje) / suma(pesos). */
public final class AffinityCalculator {
    public record Contribution(Dimension dimension, int score, double weight, double points) { }
    public record Affinity(int value, List<Contribution> contributions) { }
    private AffinityCalculator() { }

    public static Affinity calculate(Map<Dimension, Integer> scores, Map<Dimension, Double> weights) {
        if (weights == null || weights.isEmpty()) throw new IllegalArgumentException("El área no tiene reglas activas");
        double total = 0;
        for (double w : weights.values()) {
            if (w <= 0 || w > 1) throw new IllegalArgumentException("Cada peso debe ser mayor que 0 y máximo 1");
            total += w;
        }
        List<Contribution> parts = new ArrayList<>();
        double sum = 0;
        for (var entry : weights.entrySet()) {
            Integer score = scores.get(entry.getKey());
            if (score == null || score < 0 || score > 100) {
                throw new IllegalArgumentException("Cada puntaje debe estar entre 0 y 100");
            }
            double points = entry.getValue() * score / total;
            sum += points;
            parts.add(new Contribution(entry.getKey(), score, entry.getValue(), points));
        }
        parts.sort(Comparator.comparingDouble(Contribution::points).reversed()
                .thenComparing(Contribution::dimension));
        // El redondeo previo a 6 decimales evita que 74.4999999999 cambie de entero por error de punto flotante.
        int value = (int) Math.round(Math.round(sum * 1_000_000) / 1_000_000.0);
        return new Affinity(value, List.copyOf(parts));
    }
}
