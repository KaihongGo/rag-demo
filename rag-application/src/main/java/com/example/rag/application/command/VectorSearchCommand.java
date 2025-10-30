package com.example.rag.application.command;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record VectorSearchCommand(
        UUID knowledgeBaseId,
        List<Float> embedding,
        int topK,
        Map<String, String> filters,
        VectorStoreType vectorStoreType
) {

    public VectorSearchCommand {
        Objects.requireNonNull(knowledgeBaseId, "knowledgeBaseId must not be null");
        Objects.requireNonNull(embedding, "embedding must not be null");
        if (embedding.isEmpty()) {
            throw new IllegalArgumentException("embedding must not be empty");
        }
        if (topK <= 0) {
            throw new IllegalArgumentException("topK must be greater than zero");
        }
        filters = Map.copyOf(filters == null ? Map.of() : filters);
    }
}

