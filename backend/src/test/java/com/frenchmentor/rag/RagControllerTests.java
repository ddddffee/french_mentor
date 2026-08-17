package com.frenchmentor.rag;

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
import com.frenchmentor.tutor.ConversationRepository;
import com.frenchmentor.tutor.MessageRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RagControllerTests {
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
    private EvaluationRepository evaluationRepository;

    @Autowired
    private PracticeMessageRepository practiceMessageRepository;

    @Autowired
    private PracticeSessionRepository practiceSessionRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MistakeRepository mistakeRepository;

    @Autowired
    private LearningRecordRepository learningRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Course course;
    private Chapter grammarChapter;
    private Chapter cultureChapter;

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
        course.setCode("FR-RAG-TEST");
        course.setTitle("French RAG Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by RAG tests.");
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);

        grammarChapter = chapter("Past Tense", 1);
        cultureChapter = chapter("Culture", 2);
    }

    @Test
    void embedDocumentGeneratesChunkEmbeddings() throws Exception {
        String token = registerAndGetToken();
        String adminToken = createToken("rag_admin", "rag-admin@example.com", UserRole.ADMIN);
        Long documentId = uploadText(adminToken, grammarChapter, "passe compose uses avoir and etre auxiliaries");

        mockMvc.perform(post("/api/v1/admin/documents/{id}/embed", documentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.documentId").value(documentId))
                .andExpect(jsonPath("$.data.chunkCount").value(1))
                .andExpect(jsonPath("$.data.embeddedChunkCount").value(1))
                .andExpect(jsonPath("$.data.model").value("mock-hashing-1024"));

        assertThat(chunkRepository.countByDocumentIdAndEmbeddingStatus(documentId, "EMBEDDED")).isEqualTo(1);
    }

    @Test
    void ragSearchReturnsSourcesWithCourseAndChapterFilter() throws Exception {
        String token = registerAndGetToken();
        String adminToken = createToken("rag_admin", "rag-admin@example.com", UserRole.ADMIN);
        Long grammarDocumentId = uploadText(adminToken, grammarChapter, "passe compose uses avoir and etre auxiliaries");
        Long cultureDocumentId = uploadText(adminToken, cultureChapter, "bonjour is a greeting used in daily culture");
        embed(adminToken, grammarDocumentId);
        embed(adminToken, cultureDocumentId);

        mockMvc.perform(post("/api/v1/rag/search")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "courseId", course.getId(),
                                "chapterId", grammarChapter.getId(),
                                "question", "passe compose avoir etre",
                                "similarityThreshold", 0.20
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.noEvidence").value(false))
                .andExpect(jsonPath("$.data.sources[0].documentId").value(grammarDocumentId))
                .andExpect(jsonPath("$.data.sources[0].chapterTitle").value("Past Tense"))
                .andExpect(jsonPath("$.data.sources[0].section").isNotEmpty())
                .andExpect(jsonPath("$.data.sources[0].similarity").isNumber());
    }

    @Test
    void highSimilarityThresholdReturnsNoEvidence() throws Exception {
        String token = registerAndGetToken();
        String adminToken = createToken("rag_admin", "rag-admin@example.com", UserRole.ADMIN);
        Long documentId = uploadText(adminToken, grammarChapter, "passe compose uses avoir and etre auxiliaries");
        embed(adminToken, documentId);

        mockMvc.perform(post("/api/v1/rag/search")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "courseId", course.getId(),
                                "question", "unrelated classroom vocabulary",
                                "similarityThreshold", 0.99
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.noEvidence").value(true))
                .andExpect(jsonPath("$.data.sources.length()").value(0));
    }

    @Test
    void ragSearchRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/rag/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "courseId", 1,
                                "question", "passe compose"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    private Chapter chapter(String title, int sortOrder) {
        Chapter chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setTitle(title);
        chapter.setDescription(title + " chapter.");
        chapter.setSortOrder(sortOrder);
        return chapterRepository.save(chapter);
    }

    private Long uploadText(String token, Chapter chapter, String content) throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                chapter.getTitle().replaceAll("\\s+", "-") + ".txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );
        String response = mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .param("chapterId", chapter.getId().toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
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

    private String registerAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "rag_learner",
                                "email", "rag@example.com",
                                "password", "password123"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();

        if (objectMapper.readTree(response).path("success").asBoolean()) {
            return objectMapper.readTree(response).path("data").path("token").asText();
        }

        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "email", "rag@example.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(loginResponse).path("data").path("token").asText();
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
