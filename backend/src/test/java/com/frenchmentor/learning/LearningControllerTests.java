package com.frenchmentor.learning;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.CourseStatus;
import com.frenchmentor.knowledge.DocumentChunkRepository;
import com.frenchmentor.knowledge.KnowledgeDocumentRepository;
import com.frenchmentor.practice.EvaluationRepository;
import com.frenchmentor.practice.PracticeMessageRepository;
import com.frenchmentor.practice.PracticeSessionRepository;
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
class LearningControllerTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CourseRepository courseRepository;
    @Autowired private ChapterRepository chapterRepository;
    @Autowired private LearningRecordRepository learningRecordRepository;
    @Autowired private MistakeRepository mistakeRepository;
    @Autowired private EvaluationRepository evaluationRepository;
    @Autowired private PracticeMessageRepository practiceMessageRepository;
    @Autowired private PracticeSessionRepository practiceSessionRepository;
    @Autowired private MessageRepository tutorMessageRepository;
    @Autowired private ConversationRepository conversationRepository;
    @Autowired private DocumentChunkRepository chunkRepository;
    @Autowired private KnowledgeDocumentRepository documentRepository;
    @Autowired private UserRepository userRepository;

    private Course course;
    private Chapter chapter;

    @BeforeEach
    void setUp() {
        mistakeRepository.deleteAll();
        learningRecordRepository.deleteAll();
        evaluationRepository.deleteAll();
        practiceMessageRepository.deleteAll();
        practiceSessionRepository.deleteAll();
        tutorMessageRepository.deleteAll();
        conversationRepository.deleteAll();
        chunkRepository.deleteAll();
        documentRepository.deleteAll();
        chapterRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        course = new Course();
        course.setCode("FR-LEARNING-TEST");
        course.setTitle("Learning Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by learning tests.");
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
    void finishPracticeCreatesLearningRecordAndMistake() throws Exception {
        String token = registerAndGetToken("learning_user", "learning@example.com");
        Long sessionId = createSession(token);
        send(token, sessionId, "wrong answer");
        send(token, sessionId, "Bonjour, je m'appelle Marie");
        send(token, sessionId, "Comment tu t'appelles ?");

        mockMvc.perform(get("/api/v1/learning-records").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].practiceSessionId").value(sessionId));

        Long recordId = learningRecordRepository.findByPracticeSessionId(sessionId).orElseThrow().getId();
        mockMvc.perform(get("/api/v1/learning-records/{id}", recordId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mistakes.length()").value(1))
                .andExpect(jsonPath("$.data.score").value(90));

        assertThat(mistakeRepository.findByUserIdOrderByCreatedAtDesc(userRepository.findByEmailIgnoreCase("learning@example.com").orElseThrow().getId())).hasSize(1);
    }

    @Test
    void usersCannotReadOtherUserLearningRecord() throws Exception {
        String ownerToken = registerAndGetToken("learning_owner", "learning-owner@example.com");
        Long sessionId = createSession(ownerToken);
        send(ownerToken, sessionId, "Bonjour, je m'appelle Marie");
        send(ownerToken, sessionId, "Comment tu t'appelles ?");
        Long recordId = learningRecordRepository.findByPracticeSessionId(sessionId).orElseThrow().getId();

        String otherToken = registerAndGetToken("learning_other", "learning-other@example.com");
        mockMvc.perform(get("/api/v1/learning-records/{id}", recordId).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("LEARNING_RECORD_NOT_FOUND"));
    }

    private Long createSession(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/practice-sessions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "courseId", course.getId(),
                                "chapterId", chapter.getId(),
                                "scenarioCode", "introductions"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("practiceSessionId").asLong();
    }

    private void send(String token, Long sessionId, String content) throws Exception {
        mockMvc.perform(post("/api/v1/practice-sessions/{id}/messages", sessionId)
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
