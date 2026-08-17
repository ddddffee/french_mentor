package com.frenchmentor.common.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "frenchmentor.ai.chat.provider", havingValue = "mock", matchIfMissing = true)
public class MockChatModelClient implements ChatModelClient {
    @Override
    public ChatModelResponse chat(ChatModelRequest request) {
        String userQuestion = request.messages().isEmpty() ? "" : request.messages().getLast().content();
        if (request.systemPrompt() != null && request.systemPrompt().contains("Agent Practice Evaluation")) {
            return new ChatModelResponse("mock-chat", practiceEvaluation(userQuestion));
        }
        String answer = """
                {"conclusion":"I found this in the course material: %s","explanation":"This answer is grounded in the retrieved course context. Review the cited source before practicing the expression.","courseExamples":["Use the cited sentence as your main course example."],"extraExamples":["Bonjour, je m'appelle Marie."],"learningTip":"Repeat the sentence aloud, then replace the name or greeting with your own."}
                """.formatted(escape(userQuestion));
        return new ChatModelResponse("mock-chat", answer.trim());
    }

    private String practiceEvaluation(String prompt) {
        String answer = learnerAnswer(prompt).toLowerCase();
        boolean correct = answer.contains("bonjour")
                || answer.contains("je m'appelle")
                || answer.contains("voudrais")
                || answer.contains("comment")
                || answer.contains("combien");
        if (correct) {
            return """
                    {"correct":true,"score":90,"errors":[],"knowledgePoints":[],"feedback":"Good answer. Continue to the next prompt.","nextAction":"CONTINUE","hintLevel":0}
                    """.trim();
        }
        return """
                {"correct":false,"score":45,"errors":[{"type":"expression","originalText":"","correctText":"","knowledgePointCode":"basic_expression","explanation":"The answer does not satisfy the prompt."}],"knowledgePoints":["basic_expression"],"feedback":"Use a complete French sentence that matches the prompt.","nextAction":"HINT","hintLevel":1}
                """.trim();
    }

    private String learnerAnswer(String prompt) {
        if (prompt == null) {
            return "";
        }
        int start = prompt.indexOf("Learner answer:");
        if (start < 0) {
            return prompt;
        }
        int answerStart = start + "Learner answer:".length();
        int end = prompt.indexOf('\n', answerStart);
        return end < 0 ? prompt.substring(answerStart).trim() : prompt.substring(answerStart, end).trim();
    }

    private String escape(String value) {
        return value == null ? "" : value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
