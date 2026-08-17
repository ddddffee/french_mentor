package com.frenchmentor.practice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.CourseStatus;
import com.frenchmentor.knowledge.DocumentChunkRepository;
import com.frenchmentor.knowledge.KnowledgeDocumentRepository;
import com.frenchmentor.learning.LearningRecordRepository;
import com.frenchmentor.learning.MistakeRepository;
import com.frenchmentor.tutor.ConversationRepository;
import com.frenchmentor.tutor.MessageRepository;
import com.frenchmentor.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PracticeControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private PracticeSessionRepository sessionRepository;

    @Autowired
    private PracticeMessageRepository practiceMessageRepository;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private MessageRepository tutorMessageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MistakeRepository mistakeRepository;

    @Autowired
    private LearningRecordRepository learningRecordRepository;

    @Autowired
    private UserRepository userRepository;

    private Course course;
    private Chapter chapter;

    @BeforeEach
    void setUp() {
        mistakeRepository.deleteAll();
        learningRecordRepository.deleteAll();
        evaluationRepository.deleteAll();
        practiceMessageRepository.deleteAll();
        sessionRepository.deleteAll();
        tutorMessageRepository.deleteAll();
        conversationRepository.deleteAll();
        chunkRepository.deleteAll();
        documentRepository.deleteAll();
        chapterRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        course = new Course();
        course.setCode("FR-PRACTICE-TEST");
        course.setTitle("Practice Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by practice tests.");
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);

        chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setTitle("Introductions");
        chapter.setDescription("Introduce yourself.");
        chapter.setSortOrder(1);
        chapter = chapterRepository.save(chapter);
    }

    @Test
    void scenariosRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/scenarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void createPracticeSessionStartsInWaitUserWithAgentPrompt() throws Exception {
        String token = registerAndGetToken("practice_start", "practice-start@example.com");

        mockMvc.perform(post("/api/v1/practice-sessions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(createRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.state").value("WAIT_USER"))
                .andExpect(jsonPath("$.data.agentMessage").isString());

        assertThat(sessionRepository.findAll()).hasSize(1);
        assertThat(practiceMessageRepository.findAll()).hasSize(1);
    }

    @Test
    void wrongAnswersEscalateFromHintToDetailedHintAndShowAnswer() throws Exception {
        String token = registerAndGetToken("practice_wrong", "practice-wrong@example.com");
        Long sessionId = createSession(token);

        send(token, sessionId, "I do not know")
                .andExpect(jsonPath("$.data.state").value("HINT"))
                .andExpect(jsonPath("$.data.evaluation.correct").value(false));

        send(token, sessionId, "still wrong")
                .andExpect(jsonPath("$.data.state").value("DETAILED_HINT"));

        send(token, sessionId, "wrong again")
                .andExpect(jsonPath("$.data.state").value("SHOW_ANSWER"));

        assertThat(evaluationRepository.findByPracticeSessionIdOrderByCreatedAtAsc(sessionId)).hasSize(3);
    }

    @Test
    void correctAnswersAdvanceAndCompleteSession() throws Exception {
        String token = registerAndGetToken("practice_correct", "practice-correct@example.com");
        Long sessionId = createSession(token);

        send(token, sessionId, "Bonjour, je m'appelle Marie")
                .andExpect(jsonPath("$.data.state").value("WAIT_USER"))
                .andExpect(jsonPath("$.data.evaluation.correct").value(true));

        send(token, sessionId, "Comment tu t'appelles ?")
                .andExpect(jsonPath("$.data.state").value("COMPLETED"))
                .andExpect(jsonPath("$.data.evaluation.correct").value(true));

        mockMvc.perform(get("/api/v1/practice-sessions/{id}", sessionId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.state").value("COMPLETED"))
                .andExpect(jsonPath("$.data.messages.length()").value(5))
                .andExpect(jsonPath("$.data.evaluations.length()").value(2));
    }

    @Test
    void usersCannotReadOtherUserPracticeSession() throws Exception {
        String ownerToken = registerAndGetToken("practice_owner", "practice-owner@example.com");
        Long sessionId = createSession(ownerToken);
        String otherToken = registerAndGetToken("practice_other", "practice-other@example.com");

        mockMvc.perform(get("/api/v1/practice-sessions/{id}", sessionId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("PRACTICE_SESSION_NOT_FOUND"));
    }

    private Map<String, Object> createRequest() {
        return Map.of(
                "courseId", course.getId(),
                "chapterId", chapter.getId(),
                "scenarioCode", "introductions"
        );
    }

    private Long createSession(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/practice-sessions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(createRequest())))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("practiceSessionId").asLong();
    }

    private org.springframework.test.web.servlet.ResultActions send(String token, Long sessionId, String content) throws Exception {
        return mockMvc.perform(post("/api/v1/practice-sessions/{id}/messages", sessionId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("content", content))))
                .andExpect(status().isOk());
    }

    private String registerAndGetToken(String username, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", username,
                                "email", email,
                                "password", "password123"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("token").asText();
    }
}
