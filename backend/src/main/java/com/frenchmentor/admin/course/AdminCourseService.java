package com.frenchmentor.admin.course;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.course.CourseResponses;
import com.frenchmentor.course.CourseStatus;
import com.frenchmentor.course.KnowledgePoint;
import com.frenchmentor.course.KnowledgePointRepository;
import com.frenchmentor.knowledge.KnowledgeDocumentRepository;
import com.frenchmentor.learning.LearningRecordRepository;
import com.frenchmentor.learning.MistakeRepository;
import com.frenchmentor.practice.PracticeSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminCourseService {
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final KnowledgePointRepository knowledgePointRepository;
    private final KnowledgeDocumentRepository documentRepository;
    private final PracticeSessionRepository practiceSessionRepository;
    private final LearningRecordRepository learningRecordRepository;
    private final MistakeRepository mistakeRepository;

    public AdminCourseService(
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            KnowledgePointRepository knowledgePointRepository,
            KnowledgeDocumentRepository documentRepository,
            PracticeSessionRepository practiceSessionRepository,
            LearningRecordRepository learningRecordRepository,
            MistakeRepository mistakeRepository
    ) {
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.knowledgePointRepository = knowledgePointRepository;
        this.documentRepository = documentRepository;
        this.practiceSessionRepository = practiceSessionRepository;
        this.learningRecordRepository = learningRecordRepository;
        this.mistakeRepository = mistakeRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponses.CourseSummary> listCourses() {
        return courseRepository.findAllByOrderByTitleAsc().stream()
                .map(CourseResponses.CourseSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponses.CourseDetail getCourse(Long courseId) {
        Course course = findCourse(courseId);
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderBySortOrderAsc(courseId);
        return CourseResponses.CourseDetail.from(course, chapters);
    }

    @Transactional(readOnly = true)
    public CourseResponses.ChapterDetail getChapter(Long chapterId) {
        Chapter chapter = findChapter(chapterId);
        List<KnowledgePoint> knowledgePoints = knowledgePointRepository.findByChapterIdOrderByCodeAsc(chapterId);
        return CourseResponses.ChapterDetail.from(chapter, knowledgePoints);
    }

    @Transactional
    public CourseResponses.CourseDetail createCourse(AdminCourseRequests.CourseRequest request) {
        String code = normalizeCode(request.code());
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw validation("Course code already exists");
        }
        Course course = new Course();
        applyCourseRequest(course, request, code);
        Course saved = courseRepository.save(course);
        return CourseResponses.CourseDetail.from(saved, List.of());
    }

    @Transactional
    public CourseResponses.CourseDetail updateCourse(Long courseId, AdminCourseRequests.CourseRequest request) {
        Course course = findCourse(courseId);
        String code = normalizeCode(request.code());
        if (!course.getCode().equalsIgnoreCase(code) && courseRepository.existsByCodeIgnoreCase(code)) {
            throw validation("Course code already exists");
        }
        applyCourseRequest(course, request, code);
        Course saved = courseRepository.save(course);
        return CourseResponses.CourseDetail.from(saved, chapterRepository.findByCourseIdOrderBySortOrderAsc(saved.getId()));
    }

    @Transactional
    public AdminCourseRequests.DeleteResponse deleteCourse(Long courseId) {
        findCourse(courseId);
        if (chapterRepository.countByCourseId(courseId) > 0
                || documentRepository.countByCourseId(courseId) > 0
                || practiceSessionRepository.countByCourseId(courseId) > 0
                || learningRecordRepository.countByCourseId(courseId) > 0) {
            throw validation("Course has related data and cannot be deleted");
        }
        courseRepository.deleteById(courseId);
        return new AdminCourseRequests.DeleteResponse("DELETED");
    }

    @Transactional
    public CourseResponses.ChapterSummary createChapter(Long courseId, AdminCourseRequests.ChapterRequest request) {
        Course course = findCourse(courseId);
        Chapter chapter = new Chapter();
        chapter.setCourse(course);
        applyChapterRequest(chapter, request);
        return CourseResponses.ChapterSummary.from(chapterRepository.save(chapter));
    }

    @Transactional
    public CourseResponses.ChapterSummary updateChapter(Long chapterId, AdminCourseRequests.ChapterRequest request) {
        Chapter chapter = findChapter(chapterId);
        applyChapterRequest(chapter, request);
        return CourseResponses.ChapterSummary.from(chapterRepository.save(chapter));
    }

    @Transactional
    public AdminCourseRequests.DeleteResponse deleteChapter(Long chapterId) {
        findChapter(chapterId);
        if (knowledgePointRepository.countByChapterId(chapterId) > 0
                || documentRepository.countByChapterId(chapterId) > 0
                || practiceSessionRepository.countByChapterId(chapterId) > 0
                || learningRecordRepository.countByChapterId(chapterId) > 0) {
            throw validation("Chapter has related data and cannot be deleted");
        }
        chapterRepository.deleteById(chapterId);
        return new AdminCourseRequests.DeleteResponse("DELETED");
    }

    @Transactional
    public CourseResponses.KnowledgePointSummary createKnowledgePoint(
            Long chapterId,
            AdminCourseRequests.KnowledgePointRequest request
    ) {
        Chapter chapter = findChapter(chapterId);
        String code = normalizeCode(request.code());
        if (knowledgePointRepository.existsByChapterIdAndCodeIgnoreCase(chapterId, code)) {
            throw validation("Knowledge point code already exists in this chapter");
        }
        KnowledgePoint knowledgePoint = new KnowledgePoint();
        knowledgePoint.setChapter(chapter);
        applyKnowledgePointRequest(knowledgePoint, request, code);
        return CourseResponses.KnowledgePointSummary.from(knowledgePointRepository.save(knowledgePoint));
    }

    @Transactional
    public CourseResponses.KnowledgePointSummary updateKnowledgePoint(
            Long knowledgePointId,
            AdminCourseRequests.KnowledgePointRequest request
    ) {
        KnowledgePoint knowledgePoint = findKnowledgePoint(knowledgePointId);
        String code = normalizeCode(request.code());
        Long chapterId = knowledgePoint.getChapter().getId();
        if (!knowledgePoint.getCode().equalsIgnoreCase(code)
                && knowledgePointRepository.existsByChapterIdAndCodeIgnoreCase(chapterId, code)) {
            throw validation("Knowledge point code already exists in this chapter");
        }
        applyKnowledgePointRequest(knowledgePoint, request, code);
        return CourseResponses.KnowledgePointSummary.from(knowledgePointRepository.save(knowledgePoint));
    }

    @Transactional
    public AdminCourseRequests.DeleteResponse deleteKnowledgePoint(Long knowledgePointId) {
        findKnowledgePoint(knowledgePointId);
        if (mistakeRepository.countByKnowledgePointId(knowledgePointId) > 0) {
            throw validation("Knowledge point has related mistakes and cannot be deleted");
        }
        knowledgePointRepository.deleteById(knowledgePointId);
        return new AdminCourseRequests.DeleteResponse("DELETED");
    }

    private void applyCourseRequest(Course course, AdminCourseRequests.CourseRequest request, String code) {
        course.setCode(code);
        course.setTitle(request.title().trim());
        course.setLevel(request.level().trim().toUpperCase());
        course.setDescription(trimToNull(request.description()));
        course.setStatus(request.status() == null ? CourseStatus.PUBLISHED : request.status());
    }

    private void applyChapterRequest(Chapter chapter, AdminCourseRequests.ChapterRequest request) {
        chapter.setTitle(request.title().trim());
        chapter.setDescription(trimToNull(request.description()));
        chapter.setSortOrder(request.sortOrder());
    }

    private void applyKnowledgePointRequest(
            KnowledgePoint knowledgePoint,
            AdminCourseRequests.KnowledgePointRequest request,
            String code
    ) {
        knowledgePoint.setCode(code);
        knowledgePoint.setTitle(request.title().trim());
        knowledgePoint.setType(request.type().trim().toLowerCase());
        knowledgePoint.setDescription(trimToNull(request.description()));
    }

    private Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
    }

    private Chapter findChapter(Long chapterId) {
        return chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ApiException(ErrorCode.CHAPTER_NOT_FOUND, HttpStatus.NOT_FOUND, "Chapter not found"));
    }

    private KnowledgePoint findKnowledgePoint(Long knowledgePointId) {
        return knowledgePointRepository.findById(knowledgePointId)
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.NOT_FOUND, "Knowledge point not found"));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private ApiException validation(String message) {
        return new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, message);
    }
}
