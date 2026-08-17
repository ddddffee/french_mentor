package com.frenchmentor.admin.course;

import com.frenchmentor.common.api.ApiResponse;
import com.frenchmentor.course.CourseResponses;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminCourseController {
    private final AdminCourseService adminCourseService;

    public AdminCourseController(AdminCourseService adminCourseService) {
        this.adminCourseService = adminCourseService;
    }

    @GetMapping("/courses")
    public ApiResponse<List<CourseResponses.CourseSummary>> listCourses() {
        return ApiResponse.ok(adminCourseService.listCourses());
    }

    @GetMapping("/courses/{id}")
    public ApiResponse<CourseResponses.CourseDetail> getCourse(@PathVariable Long id) {
        return ApiResponse.ok(adminCourseService.getCourse(id));
    }

    @PostMapping("/courses")
    public ApiResponse<CourseResponses.CourseDetail> createCourse(@Valid @RequestBody AdminCourseRequests.CourseRequest request) {
        return ApiResponse.ok(adminCourseService.createCourse(request));
    }

    @PutMapping("/courses/{id}")
    public ApiResponse<CourseResponses.CourseDetail> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody AdminCourseRequests.CourseRequest request
    ) {
        return ApiResponse.ok(adminCourseService.updateCourse(id, request));
    }

    @DeleteMapping("/courses/{id}")
    public ApiResponse<AdminCourseRequests.DeleteResponse> deleteCourse(@PathVariable Long id) {
        return ApiResponse.ok(adminCourseService.deleteCourse(id));
    }

    @PostMapping("/courses/{id}/chapters")
    public ApiResponse<CourseResponses.ChapterSummary> createChapter(
            @PathVariable Long id,
            @Valid @RequestBody AdminCourseRequests.ChapterRequest request
    ) {
        return ApiResponse.ok(adminCourseService.createChapter(id, request));
    }

    @GetMapping("/chapters/{id}")
    public ApiResponse<CourseResponses.ChapterDetail> getChapter(@PathVariable Long id) {
        return ApiResponse.ok(adminCourseService.getChapter(id));
    }

    @PutMapping("/chapters/{id}")
    public ApiResponse<CourseResponses.ChapterSummary> updateChapter(
            @PathVariable Long id,
            @Valid @RequestBody AdminCourseRequests.ChapterRequest request
    ) {
        return ApiResponse.ok(adminCourseService.updateChapter(id, request));
    }

    @DeleteMapping("/chapters/{id}")
    public ApiResponse<AdminCourseRequests.DeleteResponse> deleteChapter(@PathVariable Long id) {
        return ApiResponse.ok(adminCourseService.deleteChapter(id));
    }

    @PostMapping("/chapters/{id}/knowledge-points")
    public ApiResponse<CourseResponses.KnowledgePointSummary> createKnowledgePoint(
            @PathVariable Long id,
            @Valid @RequestBody AdminCourseRequests.KnowledgePointRequest request
    ) {
        return ApiResponse.ok(adminCourseService.createKnowledgePoint(id, request));
    }

    @PutMapping("/knowledge-points/{id}")
    public ApiResponse<CourseResponses.KnowledgePointSummary> updateKnowledgePoint(
            @PathVariable Long id,
            @Valid @RequestBody AdminCourseRequests.KnowledgePointRequest request
    ) {
        return ApiResponse.ok(adminCourseService.updateKnowledgePoint(id, request));
    }

    @DeleteMapping("/knowledge-points/{id}")
    public ApiResponse<AdminCourseRequests.DeleteResponse> deleteKnowledgePoint(@PathVariable Long id) {
        return ApiResponse.ok(adminCourseService.deleteKnowledgePoint(id));
    }
}
