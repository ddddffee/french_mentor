package com.frenchmentor.admin.document;

import com.frenchmentor.common.api.ApiResponse;
import com.frenchmentor.knowledge.DocumentIngestionService;
import com.frenchmentor.knowledge.DocumentResponses;
import com.frenchmentor.rag.DocumentEmbeddingService;
import com.frenchmentor.rag.RagResponses;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/documents")
public class AdminDocumentController {
    private final DocumentIngestionService documentIngestionService;
    private final DocumentEmbeddingService documentEmbeddingService;

    public AdminDocumentController(DocumentIngestionService documentIngestionService, DocumentEmbeddingService documentEmbeddingService) {
        this.documentIngestionService = documentIngestionService;
        this.documentEmbeddingService = documentEmbeddingService;
    }

    @PostMapping
    public ApiResponse<DocumentResponses.DocumentSummary> upload(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.ok(documentIngestionService.upload(courseId, chapterId, file));
    }

    @GetMapping
    public ApiResponse<List<DocumentResponses.DocumentSummary>> list() {
        return ApiResponse.ok(documentIngestionService.listDocuments());
    }

    @GetMapping("/{id}/status")
    public ApiResponse<DocumentResponses.DocumentStatusResponse> status(@PathVariable Long id) {
        return ApiResponse.ok(documentIngestionService.getStatus(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, String>> delete(@PathVariable Long id) {
        return ApiResponse.ok(documentIngestionService.delete(id));
    }

    @PostMapping("/{id}/reprocess")
    public ApiResponse<DocumentResponses.DocumentSummary> reprocess(@PathVariable Long id) {
        return ApiResponse.ok(documentIngestionService.reprocess(id));
    }

    @PostMapping("/{id}/embed")
    public ApiResponse<RagResponses.EmbeddedDocumentResponse> embed(@PathVariable Long id) {
        return ApiResponse.ok(documentEmbeddingService.embedDocument(id));
    }
}
