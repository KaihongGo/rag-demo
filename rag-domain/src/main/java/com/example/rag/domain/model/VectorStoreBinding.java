package com.example.rag.domain.model;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.Map;
import java.util.Objects;

/**
 * Describes how a knowledge base is backed by a specific vector store.
 */
public record VectorStoreBinding(
        VectorStoreType type,
        String collectionName,
        Map<String, String> connectionProperties
) {

    public VectorStoreBinding {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(collectionName, "collectionName must not be null");
        connectionProperties = Map.copyOf(connectionProperties == null ? Map.of() : connectionProperties);
    }

    public String property(String key) {
        return connectionProperties.get(key);
    }
}

