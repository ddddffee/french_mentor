package com.frenchmentor.rag;

public record DocumentVectorSearchResult(
        Long chunkId,
        Long documentId,
        String chapterTitle,
        Integer page,
        String section,
        String content,
        double similarity
) {
}
