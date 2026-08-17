package com.frenchmentor.practice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class PracticeRequests {
    private PracticeRequests() {
    }

    public record CreatePracticeSessionRequest(
            @NotNull Long courseId,
            Long chapterId,
            @NotBlank @Size(max = 80) String scenarioCode
    ) {
    }

    public record SendPracticeMessageRequest(
            @NotBlank @Size(max = 2000) String content
    ) {
    }
}
