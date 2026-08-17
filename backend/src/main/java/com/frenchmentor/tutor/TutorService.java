package com.frenchmentor.tutor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.auth.AuthUserPrincipal;
import com.frenchmentor.common.ai.ChatModelClient;
import com.frenchmentor.common.ai.ChatModelRequest;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import com.frenchmentor.course.Chapter;
import com.frenchmentor.course.ChapterRepository;
import com.frenchmentor.course.Course;
import com.frenchmentor.course.CourseRepository;
import com.frenchmentor.rag.RagRequests;
import com.frenchmentor.rag.RagResponses;
import com.frenchmentor.rag.RagSearchService;
import com.frenchmentor.user.User;
import com.frenchmentor.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TutorService {
    private static final String SYSTEM_PROMPT = """
            You are FrenchMentor AI Tutor.
            Answer using retrieved course context first.
            If no course evidence is available, say the course material does not contain enough evidence.
            Return strict JSON with keys: conclusion, explanation, courseExamples, extraExamples, learningTip.
            """;

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final RagSearchService ragSearchService;
    private final ChatModelClient chatModelClient;
    private final ObjectMapper objectMapper;

    public TutorService(
            UserRepository userRepository,
            CourseRepository courseRepository,
            ChapterRepository chapterRepository,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            RagSearchService ragSearchService,
            ChatModelClient chatModelClient,
            ObjectMapper objectMapper
    ) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.ragSearchService = ragSearchService;
        this.chatModelClient = chatModelClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TutorResponses.ConversationResponse createConversation(AuthUserPrincipal principal, TutorRequests.CreateConversationRequest request) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.USER_NOT_FOUND, HttpStatus.NOT_FOUND, "User not found"));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ApiException(ErrorCode.COURSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Course not found"));
        Chapter chapter = resolveChapter(request.courseId(), request.chapterId());

        Conversation conversation = new Conversation();
        conversation.setUser(user);
        conversation.setCourse(course);
        conversation.setChapter(chapter);
        conversation = conversationRepository.save(conversation);
        return TutorResponses.ConversationResponse.from(conversation, List.of());
    }

    @Transactional(readOnly = true)
    public TutorResponses.ConversationResponse getConversation(AuthUserPrincipal principal, Long conversationId) {
        Conversation conversation = findConversation(principal, conversationId);
        return TutorResponses.ConversationResponse.from(conversation, messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId));
    }

    @Transactional
    public TutorResponses.TutorAnswerResponse sendMessage(AuthUserPrincipal principal, Long conversationId, TutorRequests.SendMessageRequest request) {
        Conversation conversation = findConversation(principal, conversationId);
        Message userMessage = new Message();
        userMessage.setConversation(conversation);
        userMessage.setRole(MessageRole.USER);
        userMessage.setContent(request.content());
        userMessage.setMetadata(Map.of());
        messageRepository.save(userMessage);

        RagResponses.SearchResponse rag = ragSearchService.search(new RagRequests.SearchRequest(
                conversation.getCourse().getId(),
                conversation.getChapter() == null ? null : conversation.getChapter().getId(),
                request.content(),
                null,
                null
        ));
        String answer = rag.noEvidence()
                ? noEvidenceAnswer(request.content())
                : generateAnswer(conversation, request.content(), rag);

        Message assistantMessage = new Message();
        assistantMessage.setConversation(conversation);
        assistantMessage.setRole(MessageRole.ASSISTANT);
        assistantMessage.setContent(answer);
        assistantMessage.setMetadata(metadata(rag));
        assistantMessage = messageRepository.save(assistantMessage);

        return new TutorResponses.TutorAnswerResponse(assistantMessage.getId(), answer, rag.sources(), rag.noEvidence());
    }

    private Conversation findConversation(AuthUserPrincipal principal, Long conversationId) {
        return conversationRepository.findByIdAndUserId(conversationId, principal.userId())
                .orElseThrow(() -> new ApiException(ErrorCode.CONVERSATION_NOT_FOUND, HttpStatus.NOT_FOUND, "Conversation not found"));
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

    private String generateAnswer(Conversation conversation, String question, RagResponses.SearchResponse rag) {
        String prompt = """
                Course: %s
                Chapter: %s
                Question: %s
                Retrieved context:
                %s
                """.formatted(
                conversation.getCourse().getTitle(),
                conversation.getChapter() == null ? "Whole course" : conversation.getChapter().getTitle(),
                question,
                rag.chunks().stream().map(chunk -> "- chunk " + chunk.chunkId() + ": " + chunk.content()).reduce("", (left, right) -> left + "\n" + right)
        );
        String raw = chatModelClient.chat(new ChatModelRequest(
                SYSTEM_PROMPT,
                List.of(new ChatModelRequest.ChatMessage("user", prompt))
        )).content();
        return parseStructuredAnswer(raw);
    }

    private String parseStructuredAnswer(String raw) {
        try {
            JsonNode json = objectMapper.readTree(raw);
            String conclusion = json.path("conclusion").asText("");
            String explanation = json.path("explanation").asText("");
            String learningTip = json.path("learningTip").asText("");
            String answer = (conclusion + "\n\n" + explanation + "\n\nTip: " + learningTip).trim();
            return answer.isBlank() ? raw : answer;
        } catch (Exception ex) {
            return "I found relevant course material, but the tutor response could not be parsed. Please review the cited sources and try again.";
        }
    }

    private String noEvidenceAnswer(String question) {
        return "I could not find enough evidence in the current course material to answer: \"" + question + "\". Try uploading and embedding more course documents, or ask about a topic covered by the selected course.";
    }

    private Map<String, Object> metadata(RagResponses.SearchResponse rag) {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("noEvidence", rag.noEvidence());
        metadata.put("sources", rag.sources().stream().map(source -> {
            Map<String, Object> sourceMap = new LinkedHashMap<>();
            sourceMap.put("documentId", source.documentId());
            sourceMap.put("chunkId", source.chunkId());
            sourceMap.put("chapterTitle", source.chapterTitle());
            sourceMap.put("page", source.page());
            sourceMap.put("section", source.section());
            sourceMap.put("similarity", source.similarity());
            return sourceMap;
        }).toList());
        return metadata;
    }
}
