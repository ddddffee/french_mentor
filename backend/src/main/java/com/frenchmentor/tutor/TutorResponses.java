package com.frenchmentor.tutor;

import com.frenchmentor.rag.RagResponses;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class TutorResponses {
    private TutorResponses() {
    }

    public record ConversationResponse(
            Long id,
            Long courseId,
            Long chapterId,
            String status,
            List<MessageResponse> messages
    ) {
        static ConversationResponse from(Conversation conversation, List<Message> messages) {
            return new ConversationResponse(
                    conversation.getId(),
                    conversation.getCourse().getId(),
                    conversation.getChapter() == null ? null : conversation.getChapter().getId(),
                    conversation.getStatus().name(),
                    messages.stream().map(MessageResponse::from).toList()
            );
        }
    }

    public record MessageResponse(
            Long id,
            String role,
            String content,
            Instant createdAt,
            List<RagResponses.Source> sources,
            Boolean noEvidence
    ) {
        @SuppressWarnings("unchecked")
        static MessageResponse from(Message message) {
            Object sources = message.getMetadata().get("sources");
            Object noEvidence = message.getMetadata().get("noEvidence");
            return new MessageResponse(
                    message.getId(),
                    message.getRole().name(),
                    message.getContent(),
                    message.getCreatedAt(),
                    sources instanceof List<?> list ? list.stream().map(MessageResponse::sourceFrom).toList() : List.of(),
                    noEvidence instanceof Boolean value ? value : null
            );
        }

        private static RagResponses.Source sourceFrom(Object value) {
            if (value instanceof RagResponses.Source source) {
                return source;
            }
            if (value instanceof Map<?, ?> map) {
                return new RagResponses.Source(
                        longValue(map.get("documentId")),
                        longValue(map.get("chunkId")),
                        stringValue(map.get("chapterTitle")),
                        intValue(map.get("page")),
                        stringValue(map.get("section")),
                        doubleValue(map.get("similarity"))
                );
            }
            return new RagResponses.Source(null, null, null, null, null, 0.0);
        }

        private static Long longValue(Object value) {
            return value instanceof Number number ? number.longValue() : null;
        }

        private static Integer intValue(Object value) {
            return value instanceof Number number ? number.intValue() : null;
        }

        private static String stringValue(Object value) {
            return value == null ? null : value.toString();
        }

        private static double doubleValue(Object value) {
            return value instanceof Number number ? number.doubleValue() : 0.0;
        }
    }

    public record TutorAnswerResponse(
            Long messageId,
            String answer,
            List<RagResponses.Source> sources,
            boolean noEvidence
    ) {
    }
}
