package com.example.rag.domain.vector;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record VectorQuery(
        List<Float> embedding,
        int topK,
        Map<String, String> filters
) {

    public VectorQuery {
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

