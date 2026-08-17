package com.frenchmentor.course;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.learning.LearningRecordRepository;
import com.frenchmentor.learning.MistakeRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private KnowledgePointRepository knowledgePointRepository;

    @Autowired
    private UserRepository userRepository;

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
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private KnowledgeDocumentRepository documentRepository;

    @Autowired
    private MistakeRepository mistakeRepository;

    @Autowired
    private LearningRecordRepository learningRecordRepository;

    private Course course;
    private Chapter firstChapter;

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

        course = new Course();
        course.setCode("FR-A1-TEST");
        course.setTitle("French A1 Test Course");
        course.setLevel("A1");
        course.setDescription("Course used by integration tests.");
        course.setStatus(CourseStatus.PUBLISHED);
        course = courseRepository.save(course);

        firstChapter = new Chapter();
        firstChapter.setCourse(course);
        firstChapter.setTitle("Introductions");
        firstChapter.setDescription("Say hello and introduce yourself.");
        firstChapter.setSortOrder(1);
        firstChapter = chapterRepository.save(firstChapter);

        Chapter secondChapter = new Chapter();
        secondChapter.setCourse(course);
        secondChapter.setTitle("Classroom");
        secondChapter.setDescription("Classroom instructions.");
        secondChapter.setSortOrder(2);
        chapterRepository.save(secondChapter);

        KnowledgePoint knowledgePoint = new KnowledgePoint();
        knowledgePoint.setChapter(firstChapter);
        knowledgePoint.setCode("A1-INTRO-01");
        knowledgePoint.setTitle("Je m'appelle");
        knowledgePoint.setType("grammar");
        knowledgePoint.setDescription("Introduce your name.");
        knowledgePointRepository.save(knowledgePoint);
    }

    @Test
    void courseListRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void courseListReturnsPublishedCoursesForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/courses")
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].code").value("FR-A1-TEST"))
                .andExpect(jsonPath("$.data[0].title").value("French A1 Test Course"));
    }

    @Test
    void courseDetailReturnsOrderedChapters() throws Exception {
        mockMvc.perform(get("/api/v1/courses/{id}", course.getId())
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(course.getId()))
                .andExpect(jsonPath("$.data.chapters[0].title").value("Introductions"))
                .andExpect(jsonPath("$.data.chapters[1].title").value("Classroom"));
    }

    @Test
    void courseChaptersEndpointReturnsChapters() throws Exception {
        mockMvc.perform(get("/api/v1/courses/{id}/chapters", course.getId())
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].sortOrder").value(1));
    }

    @Test
    void chapterDetailReturnsKnowledgePoints() throws Exception {
        mockMvc.perform(get("/api/v1/chapters/{id}", firstChapter.getId())
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.course.id").value(course.getId()))
                .andExpect(jsonPath("$.data.knowledgePoints[0].code").value("A1-INTRO-01"))
                .andExpect(jsonPath("$.data.knowledgePoints[0].type").value("grammar"));
    }

    @Test
    void missingCourseReturnsCourseNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/courses/{id}", 99999L)
                        .header("Authorization", "Bearer " + registerAndGetToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("COURSE_NOT_FOUND"));
    }

    private String registerAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "course_learner",
                                "email", "course@example.com",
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
                                "email", "course@example.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(loginResponse).path("data").path("token").asText();
    }
}
