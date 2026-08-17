package com.frenchmentor.learning;

import java.time.Instant;
import java.util.List;

public final class LearningResponses {
    private LearningResponses() {
    }

    public record LearningRecordSummary(
            Long id,
            Long practiceSessionId,
            Long courseId,
            Long chapterId,
            String scenarioCode,
            int score,
            String summary,
            int durationSeconds,
            Instant createdAt
    ) {
        static LearningRecordSummary from(LearningRecord record) {
            return new LearningRecordSummary(
                    record.getId(),
                    record.getPracticeSession().getId(),
                    record.getCourse().getId(),
                    record.getChapter() == null ? null : record.getChapter().getId(),
                    record.getPracticeSession().getScenarioCode(),
                    record.getScore(),
                    record.getSummary(),
                    record.getDurationSeconds(),
                    record.getCreatedAt()
            );
        }
    }

    public record LearningRecordDetail(
            Long id,
            Long practiceSessionId,
            Long courseId,
            Long chapterId,
            String scenarioCode,
            int score,
            String summary,
            int durationSeconds,
            List<MistakeResponse> mistakes,
            Instant createdAt
    ) {
        static LearningRecordDetail from(LearningRecord record, List<Mistake> mistakes) {
            return new LearningRecordDetail(
                    record.getId(),
                    record.getPracticeSession().getId(),
                    record.getCourse().getId(),
                    record.getChapter() == null ? null : record.getChapter().getId(),
                    record.getPracticeSession().getScenarioCode(),
                    record.getScore(),
                    record.getSummary(),
                    record.getDurationSeconds(),
                    mistakes.stream().map(MistakeResponse::from).toList(),
                    record.getCreatedAt()
            );
        }
    }

    public record MistakeResponse(
            Long id,
            Long learningRecordId,
            Long knowledgePointId,
            String errorType,
            String originalText,
            String correctText,
            String explanation,
            Instant createdAt
    ) {
        static MistakeResponse from(Mistake mistake) {
            return new MistakeResponse(
                    mistake.getId(),
                    mistake.getLearningRecord().getId(),
                    mistake.getKnowledgePoint() == null ? null : mistake.getKnowledgePoint().getId(),
                    mistake.getErrorType(),
                    mistake.getOriginalText(),
                    mistake.getCorrectText(),
                    mistake.getExplanation(),
                    mistake.getCreatedAt()
            );
        }
    }
}
