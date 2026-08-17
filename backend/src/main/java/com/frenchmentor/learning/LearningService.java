package com.frenchmentor.learning;

import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.practice.Evaluation;
import com.frenchmentor.practice.EvaluationRepository;
import com.frenchmentor.practice.PracticeSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class LearningService {
    private final LearningRecordRepository learningRecordRepository;
    private final MistakeRepository mistakeRepository;
    private final EvaluationRepository evaluationRepository;

    public LearningService(
            LearningRecordRepository learningRecordRepository,
            MistakeRepository mistakeRepository,
            EvaluationRepository evaluationRepository
    ) {
        this.learningRecordRepository = learningRecordRepository;
        this.mistakeRepository = mistakeRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional
    public LearningRecord ensureRecordFor(PracticeSession session) {
        return learningRecordRepository.findByPracticeSessionId(session.getId())
                .orElseGet(() -> createRecord(session));
    }

    @Transactional(readOnly = true)
    public List<LearningResponses.LearningRecordSummary> listRecords(AuthUserPrincipal principal) {
        return learningRecordRepository.findByUserIdOrderByCreatedAtDesc(principal.userId())
                .stream()
                .map(LearningResponses.LearningRecordSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LearningResponses.LearningRecordDetail getRecord(AuthUserPrincipal principal, Long id) {
        LearningRecord record = learningRecordRepository.findByIdAndUserId(id, principal.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.LEARNING_RECORD_NOT_FOUND, HttpStatus.NOT_FOUND, "Learning record not found"));
        return LearningResponses.LearningRecordDetail.from(record, mistakeRepository.findByLearningRecordIdOrderByCreatedAtAsc(id));
    }

    @Transactional(readOnly = true)
    public List<LearningResponses.MistakeResponse> listMistakes(AuthUserPrincipal principal) {
        return mistakeRepository.findByUserIdOrderByCreatedAtDesc(principal.userId())
                .stream()
                .map(LearningResponses.MistakeResponse::from)
                .toList();
    }

    private LearningRecord createRecord(PracticeSession session) {
        List<Evaluation> evaluations = evaluationRepository.findByPracticeSessionIdOrderByCreatedAtAsc(session.getId());
        int score = evaluations.stream().mapToInt(Evaluation::getScore).max().orElse(session.getScore() == null ? 0 : session.getScore());
        long wrongCount = evaluations.stream().filter(evaluation -> !evaluation.isCorrect()).count();

        LearningRecord record = new LearningRecord();
        record.setUser(session.getUser());
        record.setPracticeSession(session);
        record.setCourse(session.getCourse());
        record.setChapter(session.getChapter());
        record.setScore(score);
        record.setSummary(summary(score, evaluations.size(), wrongCount));
        record.setDurationSeconds(durationSeconds(session.getStartedAt(), session.getEndedAt()));
        record = learningRecordRepository.save(record);

        for (Evaluation evaluation : evaluations) {
            if (!evaluation.isCorrect()) {
                createMistakes(record, evaluation);
            }
        }
        return record;
    }

    private void createMistakes(LearningRecord record, Evaluation evaluation) {
        if (evaluation.getErrors().isEmpty()) {
            Mistake mistake = new Mistake();
            mistake.setUser(record.getUser());
            mistake.setLearningRecord(record);
            mistake.setErrorType("practice");
            mistake.setExplanation(evaluation.getFeedback());
            mistakeRepository.save(mistake);
            return;
        }
        for (Map<String, Object> error : evaluation.getErrors()) {
            Mistake mistake = new Mistake();
            mistake.setUser(record.getUser());
            mistake.setLearningRecord(record);
            mistake.setErrorType(stringValue(error.get("type"), "practice"));
            mistake.setOriginalText(stringValue(error.get("originalText"), ""));
            mistake.setCorrectText(stringValue(error.get("correctText"), ""));
            mistake.setExplanation(stringValue(error.get("explanation"), evaluation.getFeedback()));
            mistakeRepository.save(mistake);
        }
    }

    private String summary(int score, int evaluationCount, long wrongCount) {
        if (evaluationCount == 0) {
            return "Practice finished without recorded evaluations.";
        }
        if (wrongCount == 0) {
            return "Practice completed with accurate answers. Keep reinforcing the same expressions aloud.";
        }
        return "Practice completed with " + wrongCount + " answer(s) needing review. Revisit the recorded mistakes before the next session.";
    }

    private int durationSeconds(Instant startedAt, Instant endedAt) {
        Instant end = endedAt == null ? Instant.now() : endedAt;
        return Math.max(0, (int) Duration.between(startedAt, end).toSeconds());
    }

    private String stringValue(Object value, String fallback) {
        return Objects.toString(value, fallback);
    }
}
