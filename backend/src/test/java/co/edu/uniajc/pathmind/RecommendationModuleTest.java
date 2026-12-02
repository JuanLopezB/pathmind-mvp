package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import co.edu.uniajc.pathmind.catalog.*;
import co.edu.uniajc.pathmind.profile.*;
import co.edu.uniajc.pathmind.recommendation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Tabla de decision del modulo 3: reglas activas x preferencias registradas x coincidencias. */
class RecommendationModuleTest {
    private final RuleRepository rules = mock(RuleRepository.class);
    private final ProgramRepository programs = mock(ProgramRepository.class);
    private final RiasecResultRepository results = mock(RiasecResultRepository.class);
    private final PreferenceRepository preferences = mock(PreferenceRepository.class);
    private final RecommendationService service = new RecommendationService(rules, programs,
            mock(AreaRepository.class), results, preferences);

    private final Area technology = area(1L, "Tecnología");
    private final Area health = area(2L, "Salud");
    private final Area empty = area(3L, "Sin reglas");

    private static Area area(Long id, String name) {
        Area a = new Area(name, "x");
        ReflectionTestUtils.setField(a, "id", id);
        return a;
    }

    private static Program program(String name, Area area, Modality modality) {
        Program p = new Program();
        p.update(name, new University("U " + name, "Cali", UniversityType.PUBLIC), area, modality, 8,
                BigDecimal.TEN, "prueba");
        return p;
    }

    @BeforeEach void arrange() {
        RiasecResult result = new RiasecResult(9L);
        // Investigador 90, Social 40, los demas 0
        result.apply(new EnumMap<>(Map.of(Dimension.REALISTIC, 0, Dimension.INVESTIGATIVE, 90, Dimension.ARTISTIC, 0,
                Dimension.SOCIAL, 40, Dimension.ENTERPRISING, 0, Dimension.CONVENTIONAL, 0)), LocalDateTime.now());
        when(results.findByUserId(9L)).thenReturn(Optional.of(result));
        when(rules.findByActiveTrue()).thenReturn(List.of(
                new Rule(technology, Dimension.INVESTIGATIVE, BigDecimal.ONE, 1),
                new Rule(health, Dimension.SOCIAL, BigDecimal.ONE, 1)));
    }

    // Regla de decision 1: con reglas y sin preferencias -> ordena por afinidad y no marca coincidencias
    @Test void test_recommend_orden_por_afinidad() {
        when(programs.findByActiveTrue()).thenReturn(List.of(
                program("Enfermería", health, Modality.ONSITE), program("Sistemas", technology, Modality.VIRTUAL)));
        var list = service.recommend(9L);
        assertEquals(List.of(90, 40), list.stream().map(Recommendation::affinity).toList());
        assertTrue(list.get(0).matches().isEmpty());
    }

    // Regla de decision 2: area sin reglas activas -> el programa no se recomienda
    @Test void test_recommend_excluye_area_sin_reglas() {
        when(programs.findByActiveTrue()).thenReturn(List.of(
                program("Sistemas", technology, Modality.VIRTUAL), program("Otro", empty, Modality.VIRTUAL)));
        assertEquals(1, service.recommend(9L).size());
    }

    // Regla de decision 3: misma afinidad -> primero el que mas coincide, sin cambiar el puntaje
    @Test void test_recommend_preferencias_desempatan() {
        Preference preference = new Preference(9L);
        preference.apply(Modality.VIRTUAL, "Cali", null);
        when(preferences.findByUserId(9L)).thenReturn(Optional.of(preference));
        when(programs.findByActiveTrue()).thenReturn(List.of(
                program("A presencial", technology, Modality.ONSITE), program("B virtual", technology, Modality.VIRTUAL)));
        var list = service.recommend(9L);
        assertEquals("B virtual", list.get(0).program().getName());
        assertEquals(List.of("Modalidad", "Ciudad"), list.get(0).matches());
        assertEquals(list.get(0).affinity(), list.get(1).affinity());
    }

    // Regla de decision 4: una coincidencia no supera a una afinidad mayor
    @Test void test_recommend_preferencias_no_alteran_ranking_por_puntaje() {
        Preference preference = new Preference(9L);
        preference.apply(Modality.ONSITE, null, null);
        when(preferences.findByUserId(9L)).thenReturn(Optional.of(preference));
        when(programs.findByActiveTrue()).thenReturn(List.of(
                program("Enfermería", health, Modality.ONSITE), program("Sistemas", technology, Modality.VIRTUAL)));
        assertEquals("Sistemas", service.recommend(9L).get(0).program().getName());
    }

    // RN-04: la explicacion nombra el area, la dimension, el puntaje y el peso
    @Test void test_recommend_explicacion_completa() {
        when(programs.findByActiveTrue()).thenReturn(List.of(program("Sistemas", technology, Modality.VIRTUAL)));
        assertEquals("Pertenece al área Tecnología. Lo que más aporta a tu afinidad es: Investigador (tu puntaje 90, peso 100%).",
                service.recommend(9L).get(0).explanation());
    }
}
