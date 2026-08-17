package com.frenchmentor.rag;

import com.frenchmentor.knowledge.DocumentChunk;
import com.frenchmentor.knowledge.DocumentChunkRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Profile("test")
public class InMemoryDocumentVectorStore implements DocumentVectorStore {
    private final DocumentChunkRepository chunkRepository;
    private final Map<Long, List<Double>> vectors = new ConcurrentHashMap<>();

    public InMemoryDocumentVectorStore(DocumentChunkRepository chunkRepository) {
        this.chunkRepository = chunkRepository;
    }

    @Override
    public void updateEmbedding(Long chunkId, List<Double> vector, String model) {
        vectors.put(chunkId, vector);
        chunkRepository.findById(chunkId).ifPresent(chunk -> {
            chunk.setEmbeddingModel(model);
            chunk.setEmbeddingStatus("EMBEDDED");
            chunkRepository.save(chunk);
        });
    }

    @Override
    public List<DocumentVectorSearchResult> search(Long courseId, Long chapterId, List<Double> queryVector, int topK, double threshold) {
        return chunkRepository.findAll().stream()
                .filter(chunk -> chunk.getCourse().getId().equals(courseId))
                .filter(chunk -> chapterId == null || (chunk.getChapter() != null && chunk.getChapter().getId().equals(chapterId)))
                .filter(chunk -> "EMBEDDED".equals(chunk.getEmbeddingStatus()))
                .map(chunk -> toResult(chunk, cosine(queryVector, vectors.get(chunk.getId()))))
                .filter(result -> result.similarity() >= threshold)
                .sorted(Comparator.comparingDouble(DocumentVectorSearchResult::similarity).reversed())
                .limit(topK)
                .toList();
    }

    private DocumentVectorSearchResult toResult(DocumentChunk chunk, double similarity) {
        return new DocumentVectorSearchResult(
                chunk.getId(),
                chunk.getDocument().getId(),
                chunk.getChapter() == null ? null : chunk.getChapter().getTitle(),
                metadataInt(chunk, "page"),
                metadataString(chunk, "section"),
                chunk.getContent(),
                similarity
        );
    }

    private double cosine(List<Double> left, List<Double> right) {
        if (left == null || right == null || left.size() != right.size()) {
            return 0.0;
        }
        double dot = 0.0;
        double leftNorm = 0.0;
        double rightNorm = 0.0;
        for (int i = 0; i < left.size(); i++) {
            dot += left.get(i) * right.get(i);
            leftNorm += left.get(i) * left.get(i);
            rightNorm += right.get(i) * right.get(i);
        }
        if (leftNorm == 0.0 || rightNorm == 0.0) {
            return 0.0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private Integer metadataInt(DocumentChunk chunk, String key) {
        Object value = chunk.getMetadata().get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private String metadataString(DocumentChunk chunk, String key) {
        Object value = chunk.getMetadata().get(key);
        return value == null ? null : value.toString();
    }
}
