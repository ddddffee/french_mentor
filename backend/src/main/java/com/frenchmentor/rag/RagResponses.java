package com.frenchmentor.rag;

import java.util.List;

public final class RagResponses {
    private RagResponses() {
    }

    public record EmbeddedDocumentResponse(Long documentId, int chunkCount, int embeddedChunkCount, String model) {
    }

    public record SearchResponse(
            String question,
            Long courseId,
            Long chapterId,
            boolean noEvidence,
            List<RetrievedChunk> chunks,
            List<Source> sources
    ) {
    }

    public record RetrievedChunk(
            Long chunkId,
            Long documentId,
            String content,
            double similarity,
            Source source
    ) {
    }

    public record Source(
            Long documentId,
            Long chunkId,
            String chapterTitle,
            Integer page,
            String section,
            double similarity
    ) {
    }
}
