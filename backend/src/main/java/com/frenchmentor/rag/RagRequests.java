package com.frenchmentor.rag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class RagRequests {
    private RagRequests() {
    }

    public record SearchRequest(
            @NotNull Long courseId,
            Long chapterId,
            @NotBlank String question,
            Integer topK,
            Double similarityThreshold
    ) {
    }
}
