package com.frenchmentor.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.KnowledgePointRepository;
import com.frenchmentor.knowledge.DocumentChunkRepository;
import com.frenchmentor.knowledge.KnowledgeDocumentRepository;
import com.frenchmentor.learning.LearningRecordRepository;
import com.frenchmentor.learning.MistakeRepository;
import com.frenchmentor.practice.EvaluationRepository;
import com.frenchmentor.practice.PracticeMessageRepository;
import com.frenchmentor.practice.PracticeSessionRepository;
import com.frenchmentor.tutor.ConversationRepository;
import com.frenchmentor.tutor.MessageRepository;
import com.frenchmentor.user.User;
import com.frenchmentor.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MistakeRepository mistakeRepository;

    @Autowired
    private LearningRecordRepository learningRecordRepository;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private PracticeMessageRepository practiceMessageRepository;

    @Autowired
    private PracticeSessionRepository practiceSessionRepository;

    @Autowired
    private MessageRepository tutorMessageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

    @Autowired
    private KnowledgePointRepository knowledgePointRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
        knowledgePointRepository.deleteAll();
        chapterRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesUserWithHashedPasswordAndReturnsToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "learner",
                                "email", "learner@example.com",
                                "password", "password123",
                                "level", "A1"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.user.email").value("learner@example.com"))
                .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist());

        User saved = userRepository.findByEmailIgnoreCase("learner@example.com").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", saved.getPasswordHash())).isTrue();
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        register("learner", "learner@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "another",
                                "email", "learner@example.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void loginReturnsTokenForValidCredentials() throws Exception {
        register("learner", "learner@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "email", "learner@example.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.user.email").value("learner@example.com"));
    }

    @Test
    void loginRejectsInvalidCredentials() throws Exception {
        register("learner", "learner@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "email", "learner@example.com",
                                "password", "wrong-password"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void currentUserRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void currentUserReturnsAuthenticatedUserWithoutPasswordHash() throws Exception {
        String token = register("learner", "learner@example.com", "password123");

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("learner@example.com"))
                .andExpect(jsonPath("$.data.role").value("LEARNER"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void invalidTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"))
                .andExpect(header().string("Set-Cookie", not(containsString("JSESSIONID"))));
    }

    @Test
    void logoutReturnsOkForAuthenticatedUser() throws Exception {
        String token = register("learner", "learner@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("OK"));
    }

    private String register(String username, String email, String password) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", username,
                                "email", email,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("token").asText();
    }
}
