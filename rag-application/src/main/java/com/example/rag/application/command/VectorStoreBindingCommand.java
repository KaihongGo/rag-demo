package com.example.rag.application.command;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.Map;
import java.util.Objects;

public record VectorStoreBindingCommand(
        VectorStoreType type,
        String collectionName,
        Map<String, String> connectionProperties
) {

    public VectorStoreBindingCommand {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(collectionName, "collectionName must not be null");
        connectionProperties = Map.copyOf(connectionProperties == null ? Map.of() : connectionProperties);
    }
}

