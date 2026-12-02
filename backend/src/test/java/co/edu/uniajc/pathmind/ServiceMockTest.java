package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import co.edu.uniajc.pathmind.catalog.*;
import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.profile.*;
import co.edu.uniajc.pathmind.recommendation.*;
import co.edu.uniajc.pathmind.user.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Pruebas unitarias de servicios con dobles de prueba (Mockito): no usan base de datos. */
class ServiceMockTest {

    // Error: no se calcula el perfil con el cuestionario incompleto y no se guarda nada
    @Test void test_finish_error_cuestionario_incompleto() {
        var questions = mock(QuestionRepository.class);
        var answers = mock(AnswerRepository.class);
        var results = mock(RiasecResultRepository.class);
        when(questions.findAllByOrderById()).thenReturn(List.of(
                new Question(1, Dimension.REALISTIC, "a"), new Question(2, Dimension.SOCIAL, "b")));
        when(answers.findByUserId(9L)).thenReturn(List.of(new Answer(9L, 1, 4)));
        var service = new ProfileService(questions, answers, results, mock(PreferenceRepository.class), Clock.systemUTC());

        var error = assertThrows(BusinessException.class, () -> service.finish(9L));

        assertEquals("Faltan 1 preguntas por responder", error.getMessage());
        verify(results, never()).save(any());
    }

    // Error: sin perfil no hay recomendaciones (RN-03)
    @Test void test_recommend_error_sin_perfil() {
        var results = mock(RiasecResultRepository.class);
        when(results.findByUserId(9L)).thenReturn(Optional.empty());
        var service = new RecommendationService(mock(RuleRepository.class), mock(ProgramRepository.class),
                mock(AreaRepository.class), results, mock(PreferenceRepository.class));

        assertThrows(BusinessException.class, () -> service.recommend(9L));
    }

    // Normal: cambiar una regla desactiva la version anterior y crea la siguiente (HU-11)
    @Test void test_saveRule_normal_nueva_version() {
        var rules = mock(RuleRepository.class);
        var areas = mock(AreaRepository.class);
        Area area = new Area("Ingeniería", "x");
        Rule old = new Rule(area, Dimension.REALISTIC, new BigDecimal("0.50"), 1);
        when(areas.findById(1L)).thenReturn(Optional.of(area));
        when(rules.findByAreaIdAndDimensionOrderByVersionDesc(1L, Dimension.REALISTIC)).thenReturn(List.of(old));
        var service = new RecommendationService(rules, mock(ProgramRepository.class), areas,
                mock(RiasecResultRepository.class), mock(PreferenceRepository.class));

        service.saveRule(1L, Dimension.REALISTIC, new BigDecimal("0.70"));

        var saved = ArgumentCaptor.forClass(Rule.class);
        verify(rules).save(saved.capture());
        assertEquals(2, saved.getValue().getVersion());
        assertFalse(old.isActive());
    }

    // Limite y error: 0 y 1.01 se rechazan
    @Test void test_saveRule_error_peso_fuera_de_rango() {
        var service = new RecommendationService(mock(RuleRepository.class), mock(ProgramRepository.class),
                mock(AreaRepository.class), mock(RiasecResultRepository.class), mock(PreferenceRepository.class));
        assertThrows(BusinessException.class, () -> service.saveRule(1L, Dimension.SOCIAL, BigDecimal.ZERO));
        assertThrows(BusinessException.class, () -> service.saveRule(1L, Dimension.SOCIAL, new BigDecimal("1.01")));
    }

    // Error: comparar exige dos programas distintos
    @Test void test_compare_error_programas_repetidos() {
        var service = new CatalogService(mock(AreaRepository.class), mock(UniversityRepository.class), mock(ProgramRepository.class));
        assertThrows(BusinessException.class, () -> service.compare(List.of(1L, 1L)));
        assertThrows(BusinessException.class, () -> service.compare(List.of(1L)));
        assertThrows(BusinessException.class, () -> service.compare(null));
    }

    // Error: un administrador no puede cambiar su propio rol
    @Test void test_changeRole_error_propio_rol() {
        var users = mock(UserRepository.class);
        var service = new AccountService(users, mock(ConsentRepository.class), Clock.systemUTC());
        assertThrows(BusinessException.class, () -> service.changeRole(1L, 1L, Role.STUDENT));
        verifyNoInteractions(users);
    }
}
