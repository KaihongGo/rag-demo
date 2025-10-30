package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateKnowledgeBaseRequest(
        @NotBlank String name,
        String description,
        @NotNull VectorStoreType defaultVectorStoreType,
        @NotEmpty List<@Valid VectorStoreBindingRequest> vectorBindings
) {
}

