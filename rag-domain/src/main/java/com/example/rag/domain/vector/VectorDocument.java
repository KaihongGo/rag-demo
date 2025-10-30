package com.example.rag.domain.vector;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record VectorDocument(
        String documentId,
        List<Float> embedding,
        String content,
        Map<String, String> metadata
) {

    public VectorDocument {
        Objects.requireNonNull(documentId, "documentId must not be null");
        Objects.requireNonNull(embedding, "embedding must not be null");
        if (embedding.isEmpty()) {
            throw new IllegalArgumentException("embedding must not be empty");
        }
        metadata = Map.copyOf(metadata == null ? Map.of() : metadata);
    }
}

