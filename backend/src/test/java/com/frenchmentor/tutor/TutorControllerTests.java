package com.frenchmentor.tutor;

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
import com.frenchmentor.practice.EvaluationRepository;
import com.frenchmentor.practice.PracticeMessageRepository;
import com.frenchmentor.practice.PracticeSessionRepository;
import com.frenchmentor.auth.JwtService;
import com.frenchmentor.user.User;
import com.frenchmentor.user.UserRepository;
import com.frenchmentor.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TutorControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private PracticeMessageRepository practiceMessageRepository;

    @Autowired
    private PracticeSessionRepository practiceSessionRepository;

    @Autowired
    private MistakeRepository mistakeRepository;

    @Autowired
    private LearningRecordRepository learningRecordRepository;

    private Course course;
    private Chapter chapter;

    @BeforeEach
    void setUp() {
        mistakeRepository.deleteAll();
        learningRecordRepository.deleteAll();
        evaluationRepository.deleteAll();
        practiceMessageRepository.deleteAll();
        practiceSessionRepository.deleteAll();
        messageRepository.deleteAll();
        conversationRepository.deleteAll();
        chunkRepository.deleteAll();
        documentRepository.deleteAll();
        chapterRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        course = new Course();
        course.setCode("FR-TUTOR-TEST");
        course.setTitle("Tutor Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by tutor tests.");
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);

        chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setTitle("Introductions");
        chapter.setDescription("Say hello and introduce yourself.");
        chapter.setSortOrder(1);
        chapter = chapterRepository.save(chapter);
    }

    @Test
    void tutorConversationRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/tutor/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("courseId", course.getId()))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void createConversationSendMessageAndFetchHistory() throws Exception {
        String token = registerAndGetToken("tutor_learner", "tutor@example.com");
        String adminToken = createToken("tutor_admin", "tutor-admin@example.com", UserRole.ADMIN);
        Long documentId = uploadText(adminToken, "How do I introduce my name?");
        embed(adminToken, documentId);

        Long conversationId = createConversation(token);

        mockMvc.perform(post("/api/v1/tutor/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("content", "How do I introduce my name?"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answer").isString())
                .andExpect(jsonPath("$.data.noEvidence").value(false))
                .andExpect(jsonPath("$.data.sources.length()").value(1));

        mockMvc.perform(get("/api/v1/tutor/conversations/{id}", conversationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.messages.length()").value(2))
                .andExpect(jsonPath("$.data.messages[0].role").value("USER"))
                .andExpect(jsonPath("$.data.messages[1].role").value("ASSISTANT"));

        assertThat(messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)).hasSize(2);
    }

    @Test
    void noEvidenceMessagePersistsConservativeAnswer() throws Exception {
        String token = registerAndGetToken("tutor_noevidence", "tutor-noevidence@example.com");
        Long conversationId = createConversation(token);

        mockMvc.perform(post("/api/v1/tutor/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("content", "Explain astrophysics."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.noEvidence").value(true))
                .andExpect(jsonPath("$.data.sources.length()").value(0))
                .andExpect(jsonPath("$.data.answer").value(org.hamcrest.Matchers.containsString("could not find enough evidence")));
    }

    @Test
    void usersCannotReadOtherUserConversation() throws Exception {
        String ownerToken = registerAndGetToken("tutor_owner", "tutor-owner@example.com");
        Long conversationId = createConversation(ownerToken);
        String otherToken = registerAndGetToken("tutor_other", "tutor-other@example.com");

        mockMvc.perform(get("/api/v1/tutor/conversations/{id}", conversationId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("CONVERSATION_NOT_FOUND"));
    }

    private Long createConversation(String token) throws Exception {
        String response = mockMvc.perform(post("/api/v1/tutor/conversations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "courseId", course.getId(),
                                "chapterId", chapter.getId()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.courseId").value(course.getId()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private Long uploadText(String token, String content) throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "tutor.txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );
        String response = mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .param("chapterId", chapter.getId().toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private void embed(String token, Long documentId) throws Exception {
        mockMvc.perform(post("/api/v1/admin/documents/{id}/embed", documentId)
                        .header("Authorization", "Bearer " + token))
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

    private String createToken(String username, String email, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(role);
        user.setLevel("A1");
        return jwtService.generateToken(userRepository.save(user));
    }
}
