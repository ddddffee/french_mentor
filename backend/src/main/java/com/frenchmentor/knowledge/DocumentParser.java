package com.frenchmentor.knowledge;

import java.io.IOException;
import java.nio.file.Path;

public interface DocumentParser {
    boolean supports(DocumentFileType fileType);

    ParsedDocument parse(Path path) throws IOException;
}
