package com.frenchmentor.knowledge;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DocumentChunker {
    static final int CHUNK_SIZE = 800;
    static final int CHUNK_OVERLAP = 120;

    public List<ChunkDraft> chunk(ParsedDocument document) {
        List<ChunkDraft> chunks = new ArrayList<>();
        for (ParsedSection section : document.sections()) {
            String cleaned = normalize(section.content());
            if (cleaned.isBlank()) {
                continue;
            }
            int start = 0;
            while (start < cleaned.length()) {
                int end = Math.min(start + CHUNK_SIZE, cleaned.length());
                if (end < cleaned.length()) {
                    end = findBoundary(cleaned, start, end);
                }
                String content = cleaned.substring(start, end).trim();
                if (!content.isBlank()) {
                    chunks.add(new ChunkDraft(section.section(), section.page(), content));
                }
                if (end >= cleaned.length()) {
                    break;
                }
                start = Math.max(0, end - CHUNK_OVERLAP);
            }
        }
        return chunks;
    }

    private String normalize(String content) {
        return content == null ? "" : content.replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private int findBoundary(String content, int start, int fallbackEnd) {
        int boundary = Math.max(content.lastIndexOf('\n', fallbackEnd), content.lastIndexOf(' ', fallbackEnd));
        if (boundary <= start + 200) {
            return fallbackEnd;
        }
        return boundary;
    }

    public record ChunkDraft(String section, Integer page, String content) {
    }
}
