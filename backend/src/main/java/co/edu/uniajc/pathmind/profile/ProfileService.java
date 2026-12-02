package co.edu.uniajc.pathmind.profile;

import co.edu.uniajc.pathmind.catalog.Modality;
import co.edu.uniajc.pathmind.catalog.UniversityType;
import co.edu.uniajc.pathmind.common.BusinessException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProfileService {
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final RiasecResultRepository results;
    private final PreferenceRepository preferences;
    private final Clock clock;

    public ProfileService(QuestionRepository questions, AnswerRepository answers, RiasecResultRepository results,
                          PreferenceRepository preferences, Clock clock) {
        this.questions = questions;
        this.answers = answers;
        this.results = results;
        this.preferences = preferences;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Question> questions() { return questions.findAllByOrderById(); }

    @Transactional(readOnly = true)
    public Map<Integer, Integer> savedAnswers(Long userId) {
        return answers.findByUserId(userId).stream().collect(Collectors.toMap(Answer::getQuestionId, Answer::getScore));
    }

    /** HU-07: guarda respuestas parciales sin perder las anteriores. */
    public void saveProgress(Long userId, Map<Integer, Integer> values) {
        Set<Integer> valid = questions().stream().map(Question::getId).collect(Collectors.toSet());
        Map<Integer, Answer> existing = answers.findByUserId(userId).stream()
                .collect(Collectors.toMap(Answer::getQuestionId, Function.identity()));
        values.forEach((questionId, score) -> {
            if (!valid.contains(questionId) || score == null
                    || score < RiasecCalculator.MIN || score > RiasecCalculator.MAX) {
                throw new BusinessException("Hay una respuesta que no es válida");
            }
            Answer answer = existing.get(questionId);
            if (answer == null) answers.save(new Answer(userId, questionId, score));
            else answer.setScore(score);
        });
    }

    /** HU-06: el perfil solo se calcula con el cuestionario completo. */
    public RiasecResult finish(Long userId) {
        List<Question> bank = questions();
        Map<Integer, Integer> saved = savedAnswers(userId);
        long missing = bank.stream().filter(q -> !saved.containsKey(q.getId())).count();
        if (missing > 0) throw new BusinessException("Faltan " + missing + " preguntas por responder");
        Map<Dimension, List<Integer>> grouped = bank.stream().collect(Collectors.groupingBy(Question::getDimension,
                () -> new EnumMap<>(Dimension.class), Collectors.mapping(q -> saved.get(q.getId()), Collectors.toList())));
        RiasecResult result = results.findByUserId(userId).orElseGet(() -> new RiasecResult(userId));
        result.apply(RiasecCalculator.calculate(grouped), LocalDateTime.now(clock));
        return results.save(result);
    }

    @Transactional(readOnly = true)
    public Optional<RiasecResult> result(Long userId) { return results.findByUserId(userId); }

    @Transactional(readOnly = true)
    public Optional<Preference> preference(Long userId) { return preferences.findByUserId(userId); }

    public void savePreference(Long userId, Modality modality, String city, UniversityType funding) {
        if (city != null && city.length() > 80) throw new BusinessException("La ciudad es muy larga");
        Preference p = preferences.findByUserId(userId).orElseGet(() -> new Preference(userId));
        p.apply(modality, city == null || city.isBlank() ? null : city.trim(), funding);
        preferences.save(p);
    }

    /** Derecho de supresion sobre el perfil vocacional. */
    public void deleteProfile(Long userId) {
        answers.deleteAll(answers.findByUserId(userId));
        results.findByUserId(userId).ifPresent(results::delete);
        preferences.findByUserId(userId).ifPresent(preferences::delete);
    }
}
