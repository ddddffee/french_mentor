package com.frenchmentor.knowledge;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.CourseStatus;
import com.frenchmentor.learning.LearningRecordRepository;
import com.frenchmentor.learning.MistakeRepository;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminDocumentControllerTests {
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
        course.setCode("FR-KB-TEST");
        course.setTitle("Knowledge Base Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by knowledge tests.");
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);

        chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setTitle("Knowledge Chapter");
        chapter.setDescription("Chapter used by knowledge tests.");
        chapter.setSortOrder(1);
        chapter = chapterRepository.save(chapter);
    }

    @Test
    void adminDocumentsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/admin/documents"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void uploadMarkdownCreatesDocumentAndOrderedChunks() throws Exception {
        String token = registerAndGetToken();
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lesson.md",
                "text/markdown",
                "# Salutations\nBonjour et salut.\n\n# Presentation\nJe m'appelle Marie.".getBytes(StandardCharsets.UTF_8)
        );

        String response = mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .param("chapterId", chapter.getId().toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.chunkCount").value(2))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long documentId = objectMapper.readTree(response).path("data").path("id").asLong();
        var chunks = chunkRepository.findByDocumentIdOrderByChunkIndexAsc(documentId);
        assertThat(chunks).hasSize(2);
        assertThat(chunks.get(0).getChunkIndex()).isZero();
        assertThat(chunks.get(0).getMetadata()).containsEntry("documentId", documentId.intValue());
        assertThat(chunks.get(0).getMetadata()).containsEntry("section", "Salutations");
    }

    @Test
    void listStatusReprocessAndDeleteDocument() throws Exception {
        String token = registerAndGetToken();
        Long documentId = uploadText(token);

        mockMvc.perform(get("/api/v1/admin/documents")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(documentId));

        mockMvc.perform(get("/api/v1/admin/documents/{id}/status", documentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.chunkCount").value(1));

        mockMvc.perform(post("/api/v1/admin/documents/{id}/reprocess", documentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.chunkCount").value(1));

        mockMvc.perform(delete("/api/v1/admin/documents/{id}", documentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DELETED"));

        assertThat(documentRepository.findById(documentId)).isEmpty();
        assertThat(chunkRepository.countByDocumentId(documentId)).isZero();
    }

    @Test
    void unsupportedFileTypeReturnsValidationError() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lesson.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "not supported".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void emptyExtractedTextIsStoredAsFailedDocument() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                "   ".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FAILED"))
                .andExpect(jsonPath("$.data.errorMessage").isString())
                .andExpect(jsonPath("$.data.chunkCount").value(0));
    }

    private Long uploadText(String token) throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lesson.txt",
                "text/plain",
                "Bonjour tout le monde".getBytes(StandardCharsets.UTF_8)
        );
        String response = mockMvc.perform(multipart("/api/v1/admin/documents")
                        .file(file)
                        .param("courseId", course.getId().toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private String registerAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "kb_learner",
                                "email", "kb@example.com",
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
                                "email", "kb@example.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(loginResponse).path("data").path("token").asText();
    }
}
