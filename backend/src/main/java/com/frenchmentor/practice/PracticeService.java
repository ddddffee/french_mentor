package com.frenchmentor.practice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.ai.ChatModelClient;
import com.frenchmentor.common.ai.ChatModelRequest;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.learning.LearningService;
import com.frenchmentor.user.User;
import com.frenchmentor.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PracticeService {
    private static final String SYSTEM_PROMPT = """
            You are FrenchMentor Agent Practice Evaluation.
            Evaluate the learner answer for the current French practice prompt.
            Return strict JSON with keys: correct, score, errors, knowledgePoints, feedback, nextAction, hintLevel.
            The program controls the final business state; do not invent state transitions.
            """;

    private static final List<Scenario> SCENARIOS = List.of(
            new Scenario("introductions", "Introductions", "Greet someone and say your name.", "A1", null, List.of(
                    new ScenarioStep("Say hello and introduce your name in French.", "Bonjour, je m'appelle Marie."),
                    new ScenarioStep("Ask the other person their name.", "Comment tu t'appelles ?")
            )),
            new Scenario("cafe-order", "Cafe Order", "Order a drink politely in a cafe.", "A1", null, List.of(
                    new ScenarioStep("Order one coffee politely in French.", "Je voudrais un cafe, s'il vous plait."),
                    new ScenarioStep("Ask how much it costs.", "C'est combien ?")
            ))
    );

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final PracticeSessionRepository sessionRepository;
    private final PracticeMessageRepository messageRepository;
    private final EvaluationRepository evaluationRepository;
    private final ChatModelClient chatModelClient;
    private final ObjectMapper objectMapper;
    private final PracticeStateCache stateCache;
    private final LearningService learningService;

    public PracticeService(
            UserRepository userRepository,
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            PracticeSessionRepository sessionRepository,
            PracticeMessageRepository messageRepository,
            EvaluationRepository evaluationRepository,
            ChatModelClient chatModelClient,
            ObjectMapper objectMapper,
            PracticeStateCache stateCache,
            LearningService learningService
    ) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.evaluationRepository = evaluationRepository;
        this.chatModelClient = chatModelClient;
        this.objectMapper = objectMapper;
        this.stateCache = stateCache;
        this.learningService = learningService;
    }

    @Transactional(readOnly = true)
    public List<PracticeResponses.ScenarioResponse> listScenarios(Long chapterId) {
        return SCENARIOS.stream()
                .map(scenario -> new PracticeResponses.ScenarioResponse(
                        scenario.code(),
                        scenario.title(),
                        scenario.description(),
                        scenario.level(),
                        chapterId
                ))
                .toList();
    }

    @Transactional
    public PracticeResponses.PracticeTurnResponse createSession(
            AuthUserPrincipal principal,
            PracticeRequests.CreatePracticeSessionRequest request
    ) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND, HttpStatus.NOT_FOUND, "User not found"));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
        Chapter chapter = resolveChapter(request.courseId(), request.chapterId());
        Scenario scenario = findScenario(request.scenarioCode());

        PracticeSession session = new PracticeSession();
        session.setUser(user);
        session.setCourse(course);
        session.setChapter(chapter);
        session.setScenarioCode(scenario.code());
        session.setState(PracticeState.WAIT_USER);
        session = sessionRepository.save(session);

        String agentMessage = scenario.steps().getFirst().prompt();
        saveAgentMessage(session, agentMessage, PracticeState.ASK, Map.of("expectedAnswer", scenario.steps().getFirst().expectedAnswer()));
        stateCache.cache(session);
        return new PracticeResponses.PracticeTurnResponse(session.getId(), session.getState(), agentMessage, null);
    }

    @Transactional(readOnly = true)
    public PracticeResponses.PracticeSessionResponse getSession(AuthUserPrincipal principal, Long sessionId) {
        PracticeSession session = findSession(principal, sessionId);
        return PracticeResponses.PracticeSessionResponse.from(
                session,
                messageRepository.findByPracticeSessionIdOrderByCreatedAtAsc(sessionId),
                evaluationRepository.findByPracticeSessionIdOrderByCreatedAtAsc(sessionId)
        );
    }

    @Transactional
    public PracticeResponses.PracticeTurnResponse sendMessage(
            AuthUserPrincipal principal,
            Long sessionId,
            PracticeRequests.SendPracticeMessageRequest request
    ) {
        PracticeSession session = findSession(principal, sessionId);
        if (session.getState() == PracticeState.COMPLETED) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Practice session is completed");
        }

        Scenario scenario = findScenario(session.getScenarioCode());
        ScenarioStep step = scenario.steps().get(session.getCurrentStep());
        PracticeMessage userMessage = saveUserMessage(session, request.content());
        Evaluation evaluation = evaluate(session, userMessage, step, request.content());

        String agentMessage = advanceState(session, scenario, step, evaluation);
        PracticeState agentMessageState = session.getState() == PracticeState.COMPLETED ? PracticeState.COMPLETED : session.getState();
        saveAgentMessage(session, agentMessage, agentMessageState, Map.of("currentStep", session.getCurrentStep()));
        stateCache.cache(session);

        return new PracticeResponses.PracticeTurnResponse(
                session.getId(),
                session.getState(),
                agentMessage,
                PracticeResponses.EvaluationResponse.from(evaluation)
        );
    }

    @Transactional
    public PracticeResponses.PracticeSessionResponse finish(AuthUserPrincipal principal, Long sessionId) {
        PracticeSession session = findSession(principal, sessionId);
        session.setState(PracticeState.COMPLETED);
        session.setEndedAt(Instant.now());
        sessionRepository.save(session);
        learningService.ensureRecordFor(session);
        stateCache.cache(session);
        return getSession(principal, sessionId);
    }

    private PracticeSession findSession(AuthUserPrincipal principal, Long sessionId) {
        return sessionRepository.findByIdAndUserId(sessionId, principal.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.PRACTICE_SESSION_NOT_FOUND, HttpStatus.NOT_FOUND, "Practice session not found"));
    }

    private Chapter resolveChapter(Long courseId, Long chapterId) {
        if (chapterId == null) {
            return null;
        }
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ApiException(ErrorCode.CHAPTER_NOT_FOUND, HttpStatus.NOT_FOUND, "Chapter not found"));
        if (!chapter.getCourse().getId().equals(courseId)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Chapter does not belong to course");
        }
        return chapter;
    }

    private Scenario findScenario(String scenarioCode) {
        return SCENARIOS.stream()
                .filter(scenario -> scenario.code().equals(scenarioCode))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Scenario not found"));
    }

    private PracticeMessage saveUserMessage(PracticeSession session, String content) {
        PracticeMessage message = new PracticeMessage();
        message.setPracticeSession(session);
        message.setRole(PracticeMessageRole.USER);
        message.setContent(content);
        message.setState(PracticeState.EVALUATE);
        message.setMetadata(Map.of("attemptCount", session.getAttemptCount() + 1));
        return messageRepository.save(message);
    }

    private PracticeMessage saveAgentMessage(PracticeSession session, String content, PracticeState state, Map<String, Object> metadata) {
        PracticeMessage message = new PracticeMessage();
        message.setPracticeSession(session);
        message.setRole(PracticeMessageRole.AGENT);
        message.setContent(content);
        message.setState(state);
        message.setMetadata(metadata);
        return messageRepository.save(message);
    }

    private Evaluation evaluate(PracticeSession session, PracticeMessage userMessage, ScenarioStep step, String learnerAnswer) {
        String prompt = """
                Course: %s
                Chapter: %s
                Prompt: %s
                Expected answer: %s
                Learner answer: %s
                Attempt count before this answer: %d
                """.formatted(
                session.getCourse().getTitle(),
                session.getChapter() == null ? "Whole course" : session.getChapter().getTitle(),
                step.prompt(),
                step.expectedAnswer(),
                learnerAnswer,
                session.getAttemptCount()
        );
        String raw = chatModelClient.chat(new ChatModelRequest(
                SYSTEM_PROMPT,
                List.of(new ChatModelRequest.ChatMessage("user", prompt))
        )).content();
        EvaluationDraft draft = parseEvaluation(raw, learnerAnswer);

        Evaluation evaluation = new Evaluation();
        evaluation.setPracticeSession(session);
        evaluation.setPracticeMessage(userMessage);
        evaluation.setCorrect(draft.correct());
        evaluation.setScore(draft.score());
        evaluation.setErrors(draft.errors());
        evaluation.setKnowledgePoints(draft.knowledgePoints());
        evaluation.setFeedback(draft.feedback());
        evaluation.setNextAction(draft.nextAction());
        evaluation.setHintLevel(draft.hintLevel());
        evaluation.setRawOutput(Map.of("content", raw));
        return evaluationRepository.save(evaluation);
    }

    private EvaluationDraft parseEvaluation(String raw, String learnerAnswer) {
        try {
            JsonNode json = objectMapper.readTree(raw);
            return new EvaluationDraft(
                    json.path("correct").asBoolean(false),
                    json.path("score").asInt(0),
                    objectMapper.convertValue(json.path("errors"), new TypeReference<>() {}),
                    objectMapper.convertValue(json.path("knowledgePoints"), new TypeReference<>() {}),
                    json.path("feedback").asText("Review the prompt and try again."),
                    PracticeAction.valueOf(json.path("nextAction").asText("HINT")),
                    json.path("hintLevel").asInt(1)
            );
        } catch (Exception ex) {
            boolean correct = looksCorrect(learnerAnswer);
            return new EvaluationDraft(
                    correct,
                    correct ? 90 : 45,
                    correct ? List.of() : List.of(Map.of(
                            "type", "expression",
                            "originalText", learnerAnswer,
                            "correctText", "",
                            "knowledgePointCode", "basic_expression",
                            "explanation", "The answer does not clearly satisfy the prompt."
                    )),
                    correct ? List.of() : List.of("basic_expression"),
                    correct ? "Good answer. Continue to the next prompt." : "Try again with a complete French sentence.",
                    correct ? PracticeAction.CONTINUE : PracticeAction.HINT,
                    correct ? 0 : 1
            );
        }
    }

    private String advanceState(PracticeSession session, Scenario scenario, ScenarioStep step, Evaluation evaluation) {
        if (evaluation.isCorrect()) {
            session.setScore(Math.max(session.getScore() == null ? 0 : session.getScore(), evaluation.getScore()));
            session.setAttemptCount(0);
            if (session.getCurrentStep() + 1 >= scenario.steps().size()) {
                session.setState(PracticeState.COMPLETED);
                session.setEndedAt(Instant.now());
                sessionRepository.save(session);
                learningService.ensureRecordFor(session);
                return "Practice completed. " + evaluation.getFeedback();
            }
            session.setCurrentStep(session.getCurrentStep() + 1);
            session.setState(PracticeState.WAIT_USER);
            sessionRepository.save(session);
            return evaluation.getFeedback() + "\n\nNext: " + scenario.steps().get(session.getCurrentStep()).prompt();
        }

        int attempts = session.getAttemptCount() + 1;
        session.setAttemptCount(attempts);
        if (attempts == 1) {
            session.setState(PracticeState.HINT);
            sessionRepository.save(session);
            return "Hint: focus on the key French structure. " + evaluation.getFeedback();
        }
        if (attempts == 2) {
            session.setState(PracticeState.DETAILED_HINT);
            sessionRepository.save(session);
            return "Detailed hint: use this pattern as a guide: " + step.expectedAnswer();
        }
        session.setState(PracticeState.SHOW_ANSWER);
        sessionRepository.save(session);
        return "Model answer: " + step.expectedAnswer() + "\n\nNow try to say it once more in your own voice.";
    }

    private boolean looksCorrect(String learnerAnswer) {
        String normalized = learnerAnswer.toLowerCase();
        return normalized.contains("bonjour")
                || normalized.contains("je m'appelle")
                || normalized.contains("voudrais")
                || normalized.contains("combien")
                || normalized.contains("comment");
    }

    private record Scenario(String code, String title, String description, String level, Long chapterId, List<ScenarioStep> steps) {
    }

    private record ScenarioStep(String prompt, String expectedAnswer) {
    }

    private record EvaluationDraft(
            boolean correct,
            int score,
            List<Map<String, Object>> errors,
            List<String> knowledgePoints,
            String feedback,
            PracticeAction nextAction,
            int hintLevel
    ) {
    }
}
