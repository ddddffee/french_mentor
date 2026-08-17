package com.frenchmentor.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.auth.JwtService;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.CourseStatus;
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
import com.frenchmentor.user.UserRole;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminCourseControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private KnowledgePointRepository knowledgePointRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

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
        knowledgePointRepository.deleteAll();
        chapterRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void adminCourseEndpointsRequireAdminRole() throws Exception {
        mockMvc.perform(get("/api/v1/admin/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/v1/admin/courses")
                        .header("Authorization", "Bearer " + createToken("learner", "learner@example.com", UserRole.LEARNER)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }

    @Test
    void adminCanCreateUpdateAndDeleteCourse() throws Exception {
        String token = createToken("admin", "admin@example.com", UserRole.ADMIN);

        String createResponse = mockMvc.perform(post("/api/v1/admin/courses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "code", "fr-a2-admin",
                                "title", "French A2 Admin",
                                "level", "a2",
                                "description", "Created by admin",
                                "status", "DRAFT"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("FR-A2-ADMIN"))
                .andExpect(jsonPath("$.data.level").value("A2"))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long courseId = objectMapper.readTree(createResponse).path("data").path("id").asLong();

        mockMvc.perform(put("/api/v1/admin/courses/{id}", courseId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "code", "FR-A2-ADMIN",
                                "title", "French A2 Updated",
                                "level", "A2",
                                "description", "Updated",
                                "status", "PUBLISHED"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("French A2 Updated"))
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));

        mockMvc.perform(delete("/api/v1/admin/courses/{id}", courseId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DELETED"));

        assertThat(courseRepository.findById(courseId)).isEmpty();
    }

    @Test
    void adminCanMaintainChaptersAndKnowledgePoints() throws Exception {
        String token = createToken("admin", "admin@example.com", UserRole.ADMIN);
        Course course = saveCourse("FR-A1-ADMIN");

        String chapterResponse = mockMvc.perform(post("/api/v1/admin/courses/{id}/chapters", course.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "title", "Admin Chapter",
                                "description", "Managed chapter",
                                "sortOrder", 1
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Admin Chapter"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long chapterId = objectMapper.readTree(chapterResponse).path("data").path("id").asLong();

        String knowledgeResponse = mockMvc.perform(post("/api/v1/admin/chapters/{id}/knowledge-points", chapterId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "code", "a1-admin-01",
                                "title", "Admin Knowledge",
                                "type", "Grammar",
                                "description", "Managed knowledge point"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("A1-ADMIN-01"))
                .andExpect(jsonPath("$.data.type").value("grammar"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long knowledgePointId = objectMapper.readTree(knowledgeResponse).path("data").path("id").asLong();

        mockMvc.perform(put("/api/v1/admin/knowledge-points/{id}", knowledgePointId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "code", "A1-ADMIN-01",
                                "title", "Updated Knowledge",
                                "type", "vocabulary",
                                "description", "Updated"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Updated Knowledge"));

        mockMvc.perform(delete("/api/v1/admin/knowledge-points/{id}", knowledgePointId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/admin/chapters/{id}", chapterId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deleteCourseWithChaptersReturnsValidationError() throws Exception {
        String token = createToken("admin", "admin@example.com", UserRole.ADMIN);
        Course course = saveCourse("FR-A1-LOCKED");

        mockMvc.perform(post("/api/v1/admin/courses/{id}/chapters", course.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "title", "Locked Chapter",
                                "sortOrder", 1
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/admin/courses/{id}", course.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    private Course saveCourse(String code) {
        Course course = new Course();
        course.setCode(code);
        course.setTitle(code + " Course");
        course.setLevel("A1");
        course.setDescription("Admin test course");
        course.setStatus(CourseStatus.PUBLISHED);
        return courseRepository.save(course);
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
