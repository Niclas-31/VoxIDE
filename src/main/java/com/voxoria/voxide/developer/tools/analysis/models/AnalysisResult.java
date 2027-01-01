package com.voxoria.voxide.developer.tools.analysis.models;

import java.util.Objects;

public record AnalysisResult(Type type, Severity severity, String filePath, String elementName, String message, int line) {

    public AnalysisResult {
        Objects.requireNonNull(type, "Type must not be null.");
        Objects.requireNonNull(severity, "Severity must not be null.");
        Objects.requireNonNull(filePath, "File path must not be null.");
        Objects.requireNonNull(elementName, "Element name must not be null.");
        Objects.requireNonNull(message, "Message must not be null.");

        if (line < -1) {
            throw new IllegalArgumentException("Line must be -1 or greater.");
        }
    }

    public enum Type {
        TODO,
        COMPLEXITY,
        DUPLICATE_CODE,
        UNUSED_CODE
    }

    public enum Severity {
        INFO,
        WARNING,
        ERROR
    }
}