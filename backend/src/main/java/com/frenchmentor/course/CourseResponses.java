package com.frenchmentor.course;

import java.util.List;

public final class CourseResponses {
    private CourseResponses() {
    }

    public record CourseSummary(Long id, String code, String title, String level, String description, String status) {
        public static CourseSummary from(Course course) {
            return new CourseSummary(
                    course.getId(),
                    course.getCode(),
                    course.getTitle(),
                    course.getLevel(),
                    course.getDescription(),
                    course.getStatus().name()
            );
        }
    }

    public record CourseDetail(
            Long id,
            String code,
            String title,
            String level,
            String description,
            String status,
            List<ChapterSummary> chapters
    ) {
        public static CourseDetail from(Course course, List<Chapter> chapters) {
            return new CourseDetail(
                    course.getId(),
                    course.getCode(),
                    course.getTitle(),
                    course.getLevel(),
                    course.getDescription(),
                    course.getStatus().name(),
                    chapters.stream().map(ChapterSummary::from).toList()
            );
        }
    }

    public record ChapterSummary(Long id, Long courseId, String title, String description, Integer sortOrder) {
        public static ChapterSummary from(Chapter chapter) {
            return new ChapterSummary(
                    chapter.getId(),
                    chapter.getCourse().getId(),
                    chapter.getTitle(),
                    chapter.getDescription(),
                    chapter.getSortOrder()
            );
        }
    }

    public record ChapterDetail(
            Long id,
            CourseSummary course,
            String title,
            String description,
            Integer sortOrder,
            List<KnowledgePointSummary> knowledgePoints
    ) {
        public static ChapterDetail from(Chapter chapter, List<KnowledgePoint> knowledgePoints) {
            return new ChapterDetail(
                    chapter.getId(),
                    CourseSummary.from(chapter.getCourse()),
                    chapter.getTitle(),
                    chapter.getDescription(),
                    chapter.getSortOrder(),
                    knowledgePoints.stream().map(KnowledgePointSummary::from).toList()
            );
        }
    }

    public record KnowledgePointSummary(Long id, Long chapterId, String code, String title, String type, String description) {
        public static KnowledgePointSummary from(KnowledgePoint knowledgePoint) {
            return new KnowledgePointSummary(
                    knowledgePoint.getId(),
                    knowledgePoint.getChapter().getId(),
                    knowledgePoint.getCode(),
                    knowledgePoint.getTitle(),
                    knowledgePoint.getType(),
                    knowledgePoint.getDescription()
            );
        }
    }
}
