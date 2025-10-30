package com.example.rag.application.command;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.List;
import java.util.Objects;

public record CreateKnowledgeBaseCommand(
        String name,
        String description,
        VectorStoreType defaultVectorStoreType,
        List<VectorStoreBindingCommand> vectorBindings
) {

    public CreateKnowledgeBaseCommand {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(defaultVectorStoreType, "defaultVectorStoreType must not be null");
        vectorBindings = List.copyOf(Objects.requireNonNull(vectorBindings, "vectorBindings must not be null"));
    }
}

