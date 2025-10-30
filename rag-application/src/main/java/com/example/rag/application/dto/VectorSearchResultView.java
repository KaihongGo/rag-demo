package com.example.rag.application.dto;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record VectorSearchResultView(
        VectorStoreType vectorStoreType,
        List<DocumentMatchView> matches
) {

    public VectorSearchResultView {
        Objects.requireNonNull(vectorStoreType, "vectorStoreType must not be null");
        matches = List.copyOf(Objects.requireNonNull(matches, "matches must not be null"));
    }

    public record DocumentMatchView(
            String documentId,
            double score,
            String snippet,
            Map<String, String> metadata
    ) {
        public DocumentMatchView {
            Objects.requireNonNull(documentId, "documentId must not be null");
            metadata = Map.copyOf(metadata == null ? Map.of() : metadata);
        }
    }
}

