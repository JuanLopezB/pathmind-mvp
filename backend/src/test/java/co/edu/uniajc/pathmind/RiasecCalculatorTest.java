package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.pathmind.profile.RiasecCalculator;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Funcion bajo prueba: RiasecCalculator.normalize = (suma - n) / (4n) * 100. */
class RiasecCalculatorTest {

    // Caso normal: suma 19 -> (19-5)/20*100 = 70
    @Test void test_normalize_normal() {
        List<Integer> answers = List.of(4, 5, 3, 4, 3);      // Arrange
        int result = RiasecCalculator.normalize(answers);    // Act
        assertEquals(70, result);                            // Assert
    }

    // Limite inferior: todo en 1 -> 0
    @Test void test_normalize_limite_minimo() {
        assertEquals(0, RiasecCalculator.normalize(List.of(1, 1, 1, 1, 1)));
    }

    // Limite superior: todo en 5 -> 100
    @Test void test_normalize_limite_maximo() {
        assertEquals(100, RiasecCalculator.normalize(List.of(5, 5, 5, 5, 5)));
    }

    // Error: 6 esta fuera de la escala
    @Test void test_normalize_error_valor_fuera_de_rango() {
        assertThrows(IllegalArgumentException.class, () -> RiasecCalculator.normalize(List.of(1, 2, 6, 3, 3)));
    }

    // Error: 0 esta fuera de la escala
    @Test void test_normalize_error_valor_cero() {
        assertThrows(IllegalArgumentException.class, () -> RiasecCalculator.normalize(List.of(0, 2, 3, 3, 3)));
    }

    // Error: respuesta vacia o lista vacia
    @Test void test_normalize_error_sin_respuestas() {
        assertThrows(IllegalArgumentException.class, () -> RiasecCalculator.normalize(List.of()));
        assertThrows(IllegalArgumentException.class, () -> RiasecCalculator.normalize(Arrays.asList(3, null)));
    }
}
