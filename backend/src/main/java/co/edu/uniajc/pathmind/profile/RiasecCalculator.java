package co.edu.uniajc.pathmind.profile;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Calculo puro del perfil RIASEC. */
public final class RiasecCalculator {
    public static final int MIN = 1;
    public static final int MAX = 5;
    private RiasecCalculator() { }

    /** Convierte la suma de n respuestas (1 a 5) a una escala de 0 a 100: (suma - n) / (4n) * 100. */
    public static int normalize(List<Integer> answers) {
        if (answers == null || answers.isEmpty()) {
            throw new IllegalArgumentException("Cada dimensión necesita respuestas");
        }
        int sum = 0;
        for (Integer value : answers) {
            if (value == null || value < MIN || value > MAX) {
                throw new IllegalArgumentException("Cada respuesta debe estar entre 1 y 5");
            }
            sum += value;
        }
        return (int) Math.round((sum - answers.size()) * 100.0 / (answers.size() * (MAX - MIN)));
    }

    public static Map<Dimension, Integer> calculate(Map<Dimension, List<Integer>> answers) {
        Map<Dimension, Integer> scores = new EnumMap<>(Dimension.class);
        for (Dimension d : Dimension.values()) scores.put(d, normalize(answers.get(d)));
        return scores;
    }
}
