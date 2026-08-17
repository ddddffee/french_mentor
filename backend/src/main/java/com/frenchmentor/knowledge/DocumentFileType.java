package com.frenchmentor.knowledge;

import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

import java.util.Locale;

public enum DocumentFileType {
    MARKDOWN,
    TXT,
    PDF;

    public static DocumentFileType fromFilename(String filename) {
        String lower = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".md") || lower.endsWith(".markdown")) {
            return MARKDOWN;
        }
        if (lower.endsWith(".txt")) {
            return TXT;
        }
        if (lower.endsWith(".pdf")) {
            return PDF;
        }
        throw new ApiException(ErrorCode.VALIDATION_ERROR, HttpStatus.BAD_REQUEST, "Unsupported document file type");
    }
}
