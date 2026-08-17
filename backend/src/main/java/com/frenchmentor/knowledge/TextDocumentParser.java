package com.frenchmentor.knowledge;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class TextDocumentParser implements DocumentParser {
    @Override
    public boolean supports(DocumentFileType fileType) {
        return fileType == DocumentFileType.TXT || fileType == DocumentFileType.MARKDOWN;
    }

    @Override
    public ParsedDocument parse(Path path) throws IOException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        if (content.startsWith("\uFEFF")) {
            content = content.substring(1);
        }
        List<ParsedSection> sections = extractSections(content);
        return new ParsedDocument(sections);
    }

    private List<ParsedSection> extractSections(String content) {
        List<ParsedSection> sections = new ArrayList<>();
        String currentSection = "document";
        StringBuilder currentContent = new StringBuilder();

        for (String line : content.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("#")) {
                addSection(sections, currentSection, currentContent);
                currentSection = trimmed.replaceFirst("^#+", "").trim();
                if (currentSection.isBlank()) {
                    currentSection = "document";
                }
            } else {
                currentContent.append(line).append('\n');
            }
        }
        addSection(sections, currentSection, currentContent);
        if (sections.isEmpty()) {
            sections.add(new ParsedSection("document", null, content));
        }
        return sections;
    }

    private void addSection(List<ParsedSection> sections, String section, StringBuilder content) {
        String value = content.toString().trim();
        if (!value.isBlank()) {
            sections.add(new ParsedSection(section, null, value));
            content.setLength(0);
        }
    }
}
