package com.frenchmentor.common.ai;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "frenchmentor.ai.chat.provider", havingValue = "qwen")
public class QwenChatModelClient implements ChatModelClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public QwenChatModelClient(
            RestClient.Builder restClientBuilder,
            @Value("${frenchmentor.ai.qwen.base-url}") String baseUrl,
            @Value("${frenchmentor.ai.qwen.api-key:}") String apiKey,
            @Value("${frenchmentor.ai.qwen.chat-model}") String model
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public ChatModelResponse chat(ChatModelRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "QWEN_API_KEY is required for qwen chat provider");
        }
        try {
            List<QwenMessage> messages = new ArrayList<>();
            messages.add(new QwenMessage("system", request.systemPrompt()));
            messages.addAll(request.messages().stream().map(message -> new QwenMessage(message.role(), message.content())).toList());
            QwenChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(new QwenChatRequest(model, messages))
                    .retrieve()
                    .body(QwenChatResponse.class);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new ApiException(ErrorCode.AI_TIMEOUT, HttpStatus.BAD_GATEWAY, "Chat provider returned no answer");
            }
            return new ChatModelResponse(model, response.choices().getFirst().message().content());
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(ErrorCode.AI_TIMEOUT, HttpStatus.BAD_GATEWAY, "Chat provider request failed");
        }
    }

    private record QwenChatRequest(String model, List<QwenMessage> messages) {
    }

    private record QwenMessage(String role, String content) {
    }

    private record QwenChatResponse(List<QwenChoice> choices) {
    }

    private record QwenChoice(QwenMessage message) {
    }
}
