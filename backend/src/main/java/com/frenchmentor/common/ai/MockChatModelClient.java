package com.frenchmentor.common.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "frenchmentor.ai.chat.provider", havingValue = "mock", matchIfMissing = true)
public class MockChatModelClient implements ChatModelClient {
    @Override
    public ChatModelResponse chat(ChatModelRequest request) {
        String userQuestion = request.messages().isEmpty() ? "" : request.messages().getLast().content();
        String answer = """
                {"conclusion":"I found this in the course material: %s","explanation":"This answer is grounded in the retrieved course context. Review the cited source before practicing the expression.","courseExamples":["Use the cited sentence as your main course example."],"extraExamples":["Bonjour, je m'appelle Marie."],"learningTip":"Repeat the sentence aloud, then replace the name or greeting with your own."}
                """.formatted(escape(userQuestion));
        return new ChatModelResponse("mock-chat", answer.trim());
    }

    private String escape(String value) {
        return value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
