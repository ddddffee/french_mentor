package com.frenchmentor.admin.course;

import com.frenchmentor.course.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public final class AdminCourseRequests {
    private AdminCourseRequests() {
    }

    public record CourseRequest(
            @NotBlank @Size(max = 50) String code,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 20) String level,
            String description,
            CourseStatus status
    ) {
    }

    public record ChapterRequest(
            @NotBlank @Size(max = 255) String title,
            String description,
            @NotNull @PositiveOrZero Integer sortOrder
    ) {
    }

    public record KnowledgePointRequest(
            @NotBlank @Size(max = 80) String code,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 50) String type,
            String description
    ) {
    }

    public record DeleteResponse(String status) {
    }
}
