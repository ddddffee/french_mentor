package com.frenchmentor.practice;

import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PracticeController {
    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping("/scenarios")
    public ApiResponse<List<PracticeResponses.ScenarioResponse>> scenarios(@RequestParam(required = false) Long chapterId) {
        return ApiResponse.ok(practiceService.listScenarios(chapterId));
    }

    @PostMapping("/practice-sessions")
    public ApiResponse<PracticeResponses.PracticeTurnResponse> create(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @Valid @RequestBody PracticeRequests.CreatePracticeSessionRequest request
    ) {
        return ApiResponse.ok(practiceService.createSession(principal, request));
    }

    @GetMapping("/practice-sessions/{id}")
    public ApiResponse<PracticeResponses.PracticeSessionResponse> get(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.ok(practiceService.getSession(principal, id));
    }

    @PostMapping("/practice-sessions/{id}/messages")
    public ApiResponse<PracticeResponses.PracticeTurnResponse> send(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody PracticeRequests.SendPracticeMessageRequest request
    ) {
        return ApiResponse.ok(practiceService.sendMessage(principal, id, request));
    }

    @PostMapping("/practice-sessions/{id}/finish")
    public ApiResponse<PracticeResponses.PracticeSessionResponse> finish(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.ok(practiceService.finish(principal, id));
    }
}
