package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record VectorSearchResponse(
        VectorStoreType vectorStoreType,
        List<DocumentMatchResponse> matches
) {

    public VectorSearchResponse {
        Objects.requireNonNull(vectorStoreType, "vectorStoreType must not be null");
        matches = List.copyOf(Objects.requireNonNull(matches, "matches must not be null"));
    }

    public record DocumentMatchResponse(
            String documentId,
            double score,
            String snippet,
            Map<String, String> metadata
    ) {
        public DocumentMatchResponse {
            Objects.requireNonNull(documentId, "documentId must not be null");
            metadata = Map.copyOf(metadata == null ? Map.of() : metadata);
        }
    }
}

