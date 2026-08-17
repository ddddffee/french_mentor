package com.frenchmentor.learning;

import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.api.ApiResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class LearningController {
    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/learning-records")
    public ApiResponse<List<LearningResponses.LearningRecordSummary>> listRecords(@AuthenticationPrincipal AuthUserPrincipal principal) {
        return ApiResponse.ok(learningService.listRecords(principal));
    }

    @GetMapping("/learning-records/{id}")
    public ApiResponse<LearningResponses.LearningRecordDetail> getRecord(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.ok(learningService.getRecord(principal, id));
    }

    @GetMapping("/mistakes")
    public ApiResponse<List<LearningResponses.MistakeResponse>> listMistakes(@AuthenticationPrincipal AuthUserPrincipal principal) {
        return ApiResponse.ok(learningService.listMistakes(principal));
    }
}
