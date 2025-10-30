package com.example.rag.application.command;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record UpsertDocumentCommand(
        UUID knowledgeBaseId,
        String documentId,
        List<Float> embedding,
        String content,
        Map<String, String> metadata,
        VectorStoreType vectorStoreType
) {

    public UpsertDocumentCommand {
        Objects.requireNonNull(knowledgeBaseId, "knowledgeBaseId must not be null");
        Objects.requireNonNull(documentId, "documentId must not be null");
        Objects.requireNonNull(embedding, "embedding must not be null");
        if (embedding.isEmpty()) {
            throw new IllegalArgumentException("embedding must not be empty");
        }
        metadata = Map.copyOf(metadata == null ? Map.of() : metadata);
    }
}

