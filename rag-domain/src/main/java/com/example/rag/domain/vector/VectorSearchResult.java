package com.example.rag.domain.vector;

import java.util.List;
import java.util.Objects;

public record VectorSearchResult(
        List<VectorDocumentMatch> matches
) {

    public VectorSearchResult {
        matches = List.copyOf(Objects.requireNonNull(matches, "matches must not be null"));
    }
}

