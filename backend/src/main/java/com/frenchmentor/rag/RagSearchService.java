package com.frenchmentor.rag;

import com.frenchmentor.common.ai.EmbeddingClient;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RagSearchService {
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final EmbeddingClient embeddingClient;
    private final DocumentVectorStore vectorStore;
    private final RagProperties properties;

    public RagSearchService(
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            EmbeddingClient embeddingClient,
            DocumentVectorStore vectorStore,
            RagProperties properties
    ) {
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.embeddingClient = embeddingClient;
        this.vectorStore = vectorStore;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public RagResponses.SearchResponse search(RagRequests.SearchRequest request) {
        courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
        validateChapter(request.courseId(), request.chapterId());

        int topK = request.topK() == null ? properties.getTopK() : request.topK();
        double threshold = request.similarityThreshold() == null ? properties.getSimilarityThreshold() : request.similarityThreshold();
        if (topK < 1 || topK > 20) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "topK must be between 1 and 20");
        }
        if (threshold < 0.0 || threshold > 1.0) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "similarityThreshold must be between 0 and 1");
        }

        var queryEmbedding = embeddingClient.embed(request.question());
        var results = vectorStore.search(request.courseId(), request.chapterId(), queryEmbedding.vector(), topK, threshold);
        var chunks = results.stream().map(this::toChunk).toList();
        var sources = chunks.stream().map(RagResponses.RetrievedChunk::source).toList();
        return new RagResponses.SearchResponse(
                request.question(),
                request.courseId(),
                request.chapterId(),
                chunks.isEmpty(),
                chunks,
                sources
        );
    }

    private void validateChapter(Long courseId, Long chapterId) {
        if (chapterId == null) {
            return;
        }
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ApiException(ErrorCode.CHAPTER_NOT_FOUND, HttpStatus.NOT_FOUND, "Chapter not found"));
        if (!chapter.getCourse().getId().equals(courseId)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Chapter does not belong to course");
        }
    }

    private RagResponses.RetrievedChunk toChunk(DocumentVectorSearchResult result) {
        var source = new RagResponses.Source(
                result.documentId(),
                result.chunkId(),
                result.chapterTitle(),
                result.page(),
                result.section(),
                result.similarity()
        );
        return new RagResponses.RetrievedChunk(
                result.chunkId(),
                result.documentId(),
                result.content(),
                result.similarity(),
                source
        );
    }
}
