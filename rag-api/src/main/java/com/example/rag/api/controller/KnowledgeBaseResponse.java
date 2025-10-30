package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record KnowledgeBaseResponse(
        UUID id,
        String name,
        String description,
        VectorStoreType defaultVectorStoreType,
        List<VectorBindingResponse> vectorBindings
) {

    public KnowledgeBaseResponse {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(defaultVectorStoreType, "defaultVectorStoreType must not be null");
        vectorBindings = List.copyOf(Objects.requireNonNull(vectorBindings, "vectorBindings must not be null"));
    }

    public record VectorBindingResponse(
            VectorStoreType type,
            String collectionName,
            Map<String, String> connectionProperties
    ) {
        public VectorBindingResponse {
            Objects.requireNonNull(type, "type must not be null");
            Objects.requireNonNull(collectionName, "collectionName must not be null");
            connectionProperties = Map.copyOf(connectionProperties == null ? Map.of() : connectionProperties);
        }
    }
}

