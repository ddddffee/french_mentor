package com.frenchmentor.common.ai;

import java.util.List;

public record ChatModelRequest(String systemPrompt, List<ChatMessage> messages) {
    public record ChatMessage(String role, String content) {
    }
}
