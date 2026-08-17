package com.frenchmentor.common.ai;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@ConditionalOnProperty(name = "frenchmentor.ai.embedding.provider", havingValue = "qwen")
public class QwenEmbeddingClient implements EmbeddingClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String model;
    private final int dimensions;

    public QwenEmbeddingClient(
            RestClient.Builder restClientBuilder,
            @Value("${frenchmentor.ai.qwen.base-url}") String baseUrl,
            @Value("${frenchmentor.ai.qwen.api-key:}") String apiKey,
            @Value("${frenchmentor.ai.qwen.embedding-model}") String model,
            @Value("${frenchmentor.ai.embedding.dimensions:1024}") int dimensions
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
        this.dimensions = dimensions;
    }

    @Override
    public EmbeddingResponse embed(String input) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "QWEN_API_KEY is required for qwen embedding provider");
        }
        try {
            QwenEmbeddingResponse response = restClient.post()
                    .uri("/embeddings")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(new QwenEmbeddingRequest(model, input, dimensions))
                    .retrieve()
                    .body(QwenEmbeddingResponse.class);
            if (response == null || response.data() == null || response.data().isEmpty()) {
                throw new ApiException(ErrorCode.AI_TIMEOUT, HttpStatus.BAD_GATEWAY, "Embedding provider returned no vector");
            }
            return new EmbeddingResponse(model, response.data().getFirst().embedding());
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(ErrorCode.AI_TIMEOUT, HttpStatus.BAD_GATEWAY, "Embedding provider request failed");
        }
    }

    private record QwenEmbeddingRequest(String model, String input, int dimensions) {
    }

    private record QwenEmbeddingResponse(List<QwenEmbeddingData> data) {
    }

    private record QwenEmbeddingData(List<Double> embedding) {
    }
}
