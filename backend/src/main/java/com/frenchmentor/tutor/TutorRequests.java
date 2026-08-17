package com.frenchmentor.tutor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class TutorRequests {
    private TutorRequests() {
    }

    public record CreateConversationRequest(@NotNull Long courseId, Long chapterId) {
    }

    public record SendMessageRequest(@NotBlank String content) {
    }
}
