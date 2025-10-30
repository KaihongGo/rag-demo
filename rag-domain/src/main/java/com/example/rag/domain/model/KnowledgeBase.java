package com.example.rag.domain.model;

import com.example.rag.domain.vector.VectorStoreType;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Aggregate root describing a knowledge base and its vector store bindings.
 */
public class KnowledgeBase {

    private final UUID id;
    private final String name;
    private final String description;
    private final List<VectorStoreBinding> vectorStoreBindings;
    private final VectorStoreType defaultVectorStoreType;

    public KnowledgeBase(
            UUID id,
            String name,
            String description,
            List<VectorStoreBinding> vectorStoreBindings,
            VectorStoreType defaultVectorStoreType
    ) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = description;
        this.vectorStoreBindings = List.copyOf(Objects.requireNonNull(vectorStoreBindings, "vectorStoreBindings must not be null"));
        this.defaultVectorStoreType = Objects.requireNonNull(defaultVectorStoreType, "defaultVectorStoreType must not be null");

        if (this.vectorStoreBindings.isEmpty()) {
            throw new IllegalArgumentException("KnowledgeBase requires at least one vector store binding");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<VectorStoreBinding> getVectorStoreBindings() {
        return Collections.unmodifiableList(vectorStoreBindings);
    }

    public VectorStoreType getDefaultVectorStoreType() {
        return defaultVectorStoreType;
    }

    public Optional<VectorStoreBinding> findBinding(VectorStoreType type) {
        return vectorStoreBindings.stream()
                .filter(binding -> binding.type() == type)
                .findFirst();
    }

    public VectorStoreBinding resolveBinding(VectorStoreType type) {
        return findBinding(type).orElseGet(this::defaultBinding);
    }

    public VectorStoreBinding defaultBinding() {
        return findBinding(defaultVectorStoreType)
                .orElseThrow(() -> new IllegalStateException("Default vector store binding missing for " + defaultVectorStoreType));
    }

    public KnowledgeBase withId(UUID newId) {
        return new KnowledgeBase(
                Objects.requireNonNull(newId, "newId must not be null"),
                name,
                description,
                vectorStoreBindings,
                defaultVectorStoreType
        );
    }
}

