package com.frenchmentor.course;

import com.frenchmentor.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/courses")
    public ApiResponse<List<CourseResponses.CourseSummary>> listCourses() {
        return ApiResponse.ok(courseService.listCourses());
    }

    @GetMapping("/courses/{id}")
    public ApiResponse<CourseResponses.CourseDetail> getCourse(@PathVariable Long id) {
        return ApiResponse.ok(courseService.getCourse(id));
    }

    @GetMapping("/courses/{id}/chapters")
    public ApiResponse<List<CourseResponses.ChapterSummary>> listChapters(@PathVariable Long id) {
        return ApiResponse.ok(courseService.listChapters(id));
    }

    @GetMapping("/chapters/{id}")
    public ApiResponse<CourseResponses.ChapterDetail> getChapter(@PathVariable Long id) {
        return ApiResponse.ok(courseService.getChapter(id));
    }
}
