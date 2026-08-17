package com.frenchmentor.common.ai;

import java.util.List;

public interface EmbeddingClient {
    EmbeddingResponse embed(String input);

    default List<EmbeddingResponse> embedAll(List<String> inputs) {
        return inputs.stream().map(this::embed).toList();
    }
}
