package com.frenchmentor.rag;

import java.util.List;

public interface DocumentVectorStore {
    void updateEmbedding(Long chunkId, List<Double> vector, String model);

    List<DocumentVectorSearchResult> search(Long courseId, Long chapterId, List<Double> queryVector, int topK, double threshold);
}
