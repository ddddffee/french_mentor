package com.frenchmentor.course;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final KnowledgePointRepository knowledgePointRepository;

    public CourseService(
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            KnowledgePointRepository knowledgePointRepository
    ) {
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.knowledgePointRepository = knowledgePointRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponses.CourseSummary> listCourses() {
        return courseRepository.findByStatusOrderByTitleAsc(CourseStatus.PUBLISHED).stream()
                .map(CourseResponses.CourseSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponses.CourseDetail getCourse(Long courseId) {
        Course course = findPublishedCourse(courseId);
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderBySortOrderAsc(courseId);
        return CourseResponses.CourseDetail.from(course, chapters);
    }

    @Transactional(readOnly = true)
    public List<CourseResponses.ChapterSummary> listChapters(Long courseId) {
        findPublishedCourse(courseId);
        return chapterRepository.findByCourseIdOrderBySortOrderAsc(courseId).stream()
                .map(CourseResponses.ChapterSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponses.ChapterDetail getChapter(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .filter(item -> item.getCourse().getStatus() == CourseStatus.PUBLISHED)
                .orElseThrow(() -> new ApiException(ErrorCode.CHAPTER_NOT_FOUND, HttpStatus.NOT_FOUND, "Chapter not found"));
        List<KnowledgePoint> knowledgePoints = knowledgePointRepository.findByChapterIdOrderByCodeAsc(chapterId);
        return CourseResponses.ChapterDetail.from(chapter, knowledgePoints);
    }

    private Course findPublishedCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .filter(course -> course.getStatus() == CourseStatus.PUBLISHED)
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
    }
}
