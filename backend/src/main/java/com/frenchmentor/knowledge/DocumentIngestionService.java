package com.frenchmentor.knowledge;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentIngestionService {
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final KnowledgeDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final List<DocumentParser> parsers;
    private final DocumentChunker chunker;
    private final Path documentsDir;

    public DocumentIngestionService(
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            KnowledgeDocumentRepository documentRepository,
            DocumentChunkRepository chunkRepository,
            List<DocumentParser> parsers,
            DocumentChunker chunker,
            @Value("${frenchmentor.storage.documents-dir}") String documentsDir
    ) {
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.parsers = parsers;
        this.chunker = chunker;
        this.documentsDir = Path.of(documentsDir).toAbsolutePath().normalize();
    }

    @Transactional
    public DocumentResponses.DocumentSummary upload(Long courseId, Long chapterId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Document file is required");
        }
        String filename = sanitizeFilename(file.getOriginalFilename());
        DocumentFileType fileType = DocumentFileType.fromFilename(filename);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
        Chapter chapter = resolveChapter(courseId, chapterId);

        KnowledgeDocument document = new KnowledgeDocument();
        document.setCourse(course);
        document.setChapter(chapter);
        document.setFilename(filename);
        document.setFileType(fileType);
        document.setStatus(DocumentStatus.PENDING);
        document.setStoragePath("pending");
        document = documentRepository.save(document);

        Path storagePath = storeFile(document.getId(), filename, file);
        document.setStoragePath(storagePath.toString());
        document = documentRepository.save(document);
        processDocument(document);
        return toSummary(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponses.DocumentSummary> listDocuments() {
        return documentRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponses.DocumentStatusResponse getStatus(Long documentId) {
        KnowledgeDocument document = findDocument(documentId);
        return DocumentResponses.DocumentStatusResponse.from(
                document,
                chunkRepository.countByDocumentId(documentId),
                chunkRepository.countByDocumentIdAndEmbeddingStatus(documentId, "EMBEDDED")
        );
    }

    @Transactional
    public DocumentResponses.DocumentSummary reprocess(Long documentId) {
        KnowledgeDocument document = findDocument(documentId);
        chunkRepository.deleteByDocumentId(documentId);
        chunkRepository.flush();
        processDocument(document);
        return toSummary(document);
    }

    @Transactional
    public Map<String, String> delete(Long documentId) {
        KnowledgeDocument document = findDocument(documentId);
        chunkRepository.deleteByDocumentId(documentId);
        documentRepository.delete(document);
        deleteStoredFile(document.getStoragePath());
        return Map.of("status", "DELETED");
    }

    private void processDocument(KnowledgeDocument document) {
        try {
            document.setStatus(DocumentStatus.PROCESSING);
            document.setErrorMessage(null);
            documentRepository.save(document);

            DocumentParser parser = parsers.stream()
                    .filter(candidate -> candidate.supports(document.getFileType()))
                    .findFirst()
                    .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Unsupported document file type"));
            ParsedDocument parsed = parser.parse(Path.of(document.getStoragePath()));
            List<DocumentChunker.ChunkDraft> drafts = chunker.chunk(parsed);
            if (drafts.isEmpty()) {
                throw new ApiException(ErrorCode.INGESTION_FAILED, HttpStatus.UNPROCESSABLE_ENTITY, "Document did not contain extractable text");
            }

            for (int i = 0; i < drafts.size(); i++) {
                DocumentChunker.ChunkDraft draft = drafts.get(i);
                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocument(document);
                chunk.setCourse(document.getCourse());
                chunk.setChapter(document.getChapter());
                chunk.setChunkIndex(i);
                chunk.setContent(draft.content());
                chunk.setMetadata(metadata(document, draft));
                chunk.setEmbeddingStatus("PENDING");
                chunkRepository.save(chunk);
            }
            document.setStatus(DocumentStatus.COMPLETED);
            document.setErrorMessage(null);
            documentRepository.save(document);
        } catch (ApiException ex) {
            markFailed(document, ex.getMessage());
        } catch (Exception ex) {
            markFailed(document, ex.getMessage() == null ? "Document ingestion failed" : ex.getMessage());
        }
    }

    private Chapter resolveChapter(Long courseId, Long chapterId) {
        if (chapterId == null) {
            return null;
        }
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ApiException(ErrorCode.CHAPTER_NOT_FOUND, HttpStatus.NOT_FOUND, "Chapter not found"));
        if (!chapter.getCourse().getId().equals(courseId)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Chapter does not belong to course");
        }
        return chapter;
    }

    private KnowledgeDocument findDocument(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ApiException(ErrorCode.DOCUMENT_NOT_FOUND, HttpStatus.NOT_FOUND, "Document not found"));
    }

    private Path storeFile(Long documentId, String filename, MultipartFile file) {
        try {
            Path documentDir = documentsDir.resolve(documentId.toString()).normalize();
            if (!documentDir.startsWith(documentsDir)) {
                throw new IOException("Invalid document storage path");
            }
            Files.createDirectories(documentDir);
            Path target = documentDir.resolve(filename).normalize();
            if (!target.startsWith(documentDir)) {
                throw new IOException("Invalid document filename");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        } catch (IOException ex) {
            throw new ApiException(ErrorCode.INGESTION_FAILED, HttpStatus.UNPROCESSABLE_ENTITY, "Unable to store document");
        }
    }

    private void deleteStoredFile(String storagePath) {
        if (storagePath == null || storagePath.equals("pending")) {
            return;
        }
        try {
            Path path = Path.of(storagePath).toAbsolutePath().normalize();
            if (path.startsWith(documentsDir)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
            // Database state is authoritative; a missing local file should not block deletion.
        }
    }

    private Map<String, Object> metadata(KnowledgeDocument document, DocumentChunker.ChunkDraft draft) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("courseId", document.getCourse().getId());
        metadata.put("chapterId", document.getChapter() == null ? null : document.getChapter().getId());
        metadata.put("knowledgePointId", null);
        metadata.put("documentId", document.getId());
        metadata.put("page", draft.page());
        metadata.put("section", draft.section());
        metadata.put("language", "fr");
        return metadata;
    }

    private DocumentResponses.DocumentSummary toSummary(KnowledgeDocument document) {
        Long documentId = document.getId();
        return DocumentResponses.DocumentSummary.from(
                document,
                chunkRepository.countByDocumentId(documentId),
                chunkRepository.countByDocumentIdAndEmbeddingStatus(documentId, "EMBEDDED")
        );
    }

    private void markFailed(KnowledgeDocument document, String message) {
        document.setStatus(DocumentStatus.FAILED);
        document.setErrorMessage(message);
        documentRepository.save(document);
    }

    private String sanitizeFilename(String originalFilename) {
        String filename = originalFilename == null || originalFilename.isBlank() ? "document.txt" : originalFilename;
        filename = Path.of(filename).getFileName().toString();
        return filename.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
