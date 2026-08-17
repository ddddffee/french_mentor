package com.frenchmentor.knowledge;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {
    long countByDocumentId(Long documentId);

    long countByDocumentIdAndEmbeddingStatus(Long documentId, String embeddingStatus);

    void deleteByDocumentId(Long documentId);

    List<DocumentChunk> findByDocumentIdOrderByChunkIndexAsc(Long documentId);
}
