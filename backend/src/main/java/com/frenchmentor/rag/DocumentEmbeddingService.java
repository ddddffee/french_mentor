package com.frenchmentor.rag;

import com.frenchmentor.common.ai.EmbeddingClient;
import com.frenchmentor.common.ai.EmbeddingResponse;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.knowledge.DocumentChunkRepository;
import com.frenchmentor.knowledge.DocumentStatus;
import com.frenchmentor.knowledge.KnowledgeDocument;
import com.frenchmentor.knowledge.KnowledgeDocumentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentEmbeddingService {
    private final KnowledgeDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final EmbeddingClient embeddingClient;
    private final DocumentVectorStore vectorStore;

    public DocumentEmbeddingService(
            KnowledgeDocumentRepository documentRepository,
            DocumentChunkRepository chunkRepository,
            EmbeddingClient embeddingClient,
            DocumentVectorStore vectorStore
    ) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.embeddingClient = embeddingClient;
        this.vectorStore = vectorStore;
    }

    @Transactional
    public RagResponses.EmbeddedDocumentResponse embedDocument(Long documentId) {
        KnowledgeDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ApiException(ErrorCode.DOCUMENT_NOT_FOUND, HttpStatus.NOT_FOUND, "Document not found"));
        if (document.getStatus() != DocumentStatus.COMPLETED) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Only completed documents can be embedded");
        }
        var chunks = chunkRepository.findByDocumentIdOrderByChunkIndexAsc(documentId);
        String model = null;
        int embedded = 0;
        for (var chunk : chunks) {
            EmbeddingResponse embedding = embeddingClient.embed(chunk.getContent());
            model = embedding.model();
            vectorStore.updateEmbedding(chunk.getId(), embedding.vector(), embedding.model());
            embedded++;
        }
        return new RagResponses.EmbeddedDocumentResponse(documentId, chunks.size(), embedded, model);
    }
}
