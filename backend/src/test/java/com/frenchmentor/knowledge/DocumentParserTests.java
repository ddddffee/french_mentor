package com.frenchmentor.knowledge;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentParserTests {
    @TempDir
    private Path tempDir;

    @Test
    void markdownParserExtractsHeadingSections() throws Exception {
        Path file = tempDir.resolve("lesson.md");
        Files.writeString(file, "\uFEFF# Bonjour\nBonjour means hello.\n\n# Introductions\nJe m'appelle Claire.", StandardCharsets.UTF_8);

        ParsedDocument parsed = new TextDocumentParser().parse(file);

        assertThat(parsed.sections()).hasSize(2);
        assertThat(parsed.sections().get(0).section()).isEqualTo("Bonjour");
        assertThat(parsed.sections().get(1).content()).contains("Claire");
    }

    @Test
    void chunkerUsesConfiguredSizeAndOverlap() {
        String content = "bonjour ".repeat(140);
        ParsedDocument parsed = new ParsedDocument(List.of(new ParsedSection("greetings", null, content)));

        List<DocumentChunker.ChunkDraft> chunks = new DocumentChunker().chunk(parsed);

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks.get(0).content()).hasSizeLessThanOrEqualTo(DocumentChunker.CHUNK_SIZE);
        assertThat(chunks.get(1).content()).contains("bonjour");
    }

    @Test
    void pdfParserExtractsPageText() throws Exception {
        Path file = tempDir.resolve("lesson.pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                stream.newLineAtOffset(50, 700);
                stream.showText("Bonjour depuis un PDF");
                stream.endText();
            }
            document.save(file.toFile());
        }

        ParsedDocument parsed = new PdfDocumentParser().parse(file);

        assertThat(parsed.sections()).hasSize(1);
        assertThat(parsed.sections().get(0).page()).isEqualTo(1);
        assertThat(parsed.sections().get(0).content()).contains("Bonjour");
    }
}
