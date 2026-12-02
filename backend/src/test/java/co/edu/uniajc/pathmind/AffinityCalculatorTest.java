package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.pathmind.profile.Dimension;
import co.edu.uniajc.pathmind.recommendation.AffinityCalculator;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Funcion bajo prueba: afinidad = suma(peso x puntaje) / suma(pesos), entre 0 y 100. */
class AffinityCalculatorTest {

    private static Map<Dimension, Integer> scores(int r, int i, int c) {
        return new EnumMap<>(Map.of(Dimension.REALISTIC, r, Dimension.INVESTIGATIVE, i, Dimension.CONVENTIONAL, c));
    }

    private static final Map<Dimension, Double> ENGINEERING = new EnumMap<>(Map.of(
            Dimension.REALISTIC, 0.5, Dimension.INVESTIGATIVE, 0.4, Dimension.CONVENTIONAL, 0.1));

    // Caso normal: 0.5*80 + 0.4*90 + 0.1*50 = 40 + 36 + 5 = 81
    @Test void test_calculate_normal() {
        var result = AffinityCalculator.calculate(scores(80, 90, 50), ENGINEERING);
        assertEquals(81, result.value());
    }

    // La explicacion sale ordenada por aporte: Realista (40), Investigador (36), Convencional (5)
    @Test void test_calculate_orden_de_aportes() {
        var parts = AffinityCalculator.calculate(scores(80, 90, 50), ENGINEERING).contributions();
        assertEquals(Dimension.REALISTIC, parts.get(0).dimension());
        assertEquals(40.0, parts.get(0).points(), 0.001);
        assertEquals(Dimension.CONVENTIONAL, parts.get(2).dimension());
    }

    // Limite inferior: puntajes en 0 -> 0
    @Test void test_calculate_limite_cero() {
        assertEquals(0, AffinityCalculator.calculate(scores(0, 0, 0), ENGINEERING).value());
    }

    // Limite superior: puntajes en 100 -> 100
    @Test void test_calculate_limite_cien() {
        assertEquals(100, AffinityCalculator.calculate(scores(100, 100, 100), ENGINEERING).value());
    }

    // Pesos que no suman 1: se normaliza. (0.5*80 + 0.5*40) / 1.0 y (0.2*80 + 0.2*40) / 0.4 = 60
    @Test void test_calculate_pesos_normalizados() {
        var weights = Map.of(Dimension.REALISTIC, 0.2, Dimension.INVESTIGATIVE, 0.2);
        assertEquals(60, AffinityCalculator.calculate(scores(80, 40, 0), weights).value());
    }

    // Error: area sin reglas
    @Test void test_calculate_error_sin_reglas() {
        assertThrows(IllegalArgumentException.class, () -> AffinityCalculator.calculate(scores(1, 1, 1), Map.of()));
    }

    // Error: peso invalido
    @Test void test_calculate_error_peso_invalido() {
        assertThrows(IllegalArgumentException.class,
                () -> AffinityCalculator.calculate(scores(1, 1, 1), Map.of(Dimension.REALISTIC, 1.5)));
    }

    // Error: puntaje fuera de 0 a 100
    @Test void test_calculate_error_puntaje_invalido() {
        assertThrows(IllegalArgumentException.class,
                () -> AffinityCalculator.calculate(scores(101, 1, 1), ENGINEERING));
    }
}
