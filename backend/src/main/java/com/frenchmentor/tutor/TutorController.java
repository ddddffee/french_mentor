package com.frenchmentor.tutor;

import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tutor/conversations")
public class TutorController {
    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @PostMapping
    public ApiResponse<TutorResponses.ConversationResponse> create(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @Valid @RequestBody TutorRequests.CreateConversationRequest request
    ) {
        return ApiResponse.ok(tutorService.createConversation(principal, request));
    }

    @GetMapping("/{id}")
    public ApiResponse<TutorResponses.ConversationResponse> get(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ApiResponse.ok(tutorService.getConversation(principal, id));
    }

    @PostMapping("/{id}/messages")
    public ApiResponse<TutorResponses.TutorAnswerResponse> send(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody TutorRequests.SendMessageRequest request
    ) {
        return ApiResponse.ok(tutorService.sendMessage(principal, id, request));
    }
}
