package com.frenchmentor.knowledge;

public final class DocumentResponses {
    private DocumentResponses() {
    }

    public record DocumentSummary(
            Long id,
            Long courseId,
            Long chapterId,
            String filename,
            String fileType,
            String status,
            String errorMessage,
            long chunkCount,
            long embeddedChunkCount
    ) {
        static DocumentSummary from(KnowledgeDocument document, long chunkCount, long embeddedChunkCount) {
            return new DocumentSummary(
                    document.getId(),
                    document.getCourse().getId(),
                    document.getChapter() == null ? null : document.getChapter().getId(),
                    document.getFilename(),
                    document.getFileType().name(),
                    document.getStatus().name(),
                    document.getErrorMessage(),
                    chunkCount,
                    embeddedChunkCount
            );
        }
    }

    public record DocumentStatusResponse(Long id, String status, String errorMessage, long chunkCount, long embeddedChunkCount) {
        static DocumentStatusResponse from(KnowledgeDocument document, long chunkCount, long embeddedChunkCount) {
            return new DocumentStatusResponse(document.getId(), document.getStatus().name(), document.getErrorMessage(), chunkCount, embeddedChunkCount);
        }
    }
}
