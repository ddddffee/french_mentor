package com.frenchmentor.common.ai;

import java.util.List;

public record EmbeddingResponse(String model, List<Double> vector) {
}
