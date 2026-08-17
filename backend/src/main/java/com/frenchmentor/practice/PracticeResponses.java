package com.frenchmentor.practice;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class PracticeResponses {
    private PracticeResponses() {
    }

    public record ScenarioResponse(
            String code,
            String title,
            String description,
            String level,
            Long chapterId
    ) {
    }

    public record PracticeSessionResponse(
            Long id,
            Long courseId,
            Long chapterId,
            String scenarioCode,
            PracticeState state,
            Integer score,
            int currentStep,
            int attemptCount,
            List<PracticeMessageResponse> messages,
            List<EvaluationResponse> evaluations
    ) {
        static PracticeSessionResponse from(
                PracticeSession session,
                List<PracticeMessage> messages,
                List<Evaluation> evaluations
        ) {
            return new PracticeSessionResponse(
                    session.getId(),
                    session.getCourse().getId(),
                    session.getChapter() == null ? null : session.getChapter().getId(),
                    session.getScenarioCode(),
                    session.getState(),
                    session.getScore(),
                    session.getCurrentStep(),
                    session.getAttemptCount(),
                    messages.stream().map(PracticeMessageResponse::from).toList(),
                    evaluations.stream().map(EvaluationResponse::from).toList()
            );
        }
    }

    public record PracticeMessageResponse(
            Long id,
            PracticeMessageRole role,
            String content,
            PracticeState state,
            Map<String, Object> metadata,
            Instant createdAt
    ) {
        static PracticeMessageResponse from(PracticeMessage message) {
            return new PracticeMessageResponse(
                    message.getId(),
                    message.getRole(),
                    message.getContent(),
                    message.getState(),
                    message.getMetadata(),
                    message.getCreatedAt()
            );
        }
    }

    public record EvaluationResponse(
            Long id,
            boolean correct,
            int score,
            List<Map<String, Object>> errors,
            List<String> knowledgePoints,
            String feedback,
            PracticeAction nextAction,
            int hintLevel
    ) {
        static EvaluationResponse from(Evaluation evaluation) {
            return new EvaluationResponse(
                    evaluation.getId(),
                    evaluation.isCorrect(),
                    evaluation.getScore(),
                    evaluation.getErrors(),
                    evaluation.getKnowledgePoints(),
                    evaluation.getFeedback(),
                    evaluation.getNextAction(),
                    evaluation.getHintLevel()
            );
        }
    }

    public record PracticeTurnResponse(
            Long practiceSessionId,
            PracticeState state,
            String agentMessage,
            EvaluationResponse evaluation
    ) {
    }
}
