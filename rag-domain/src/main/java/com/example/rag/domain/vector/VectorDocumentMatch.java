package com.example.rag.domain.vector;

import java.util.Map;
import java.util.Objects;

public record VectorDocumentMatch(
        String documentId,
        double score,
        String snippet,
        Map<String, String> metadata
) {

    public VectorDocumentMatch {
        Objects.requireNonNull(documentId, "documentId must not be null");
        metadata = Map.copyOf(metadata == null ? Map.of() : metadata);
    }
}

