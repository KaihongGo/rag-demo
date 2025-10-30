package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record VectorStoreBindingRequest(
        @NotNull VectorStoreType type,
        @NotBlank String collectionName,
        Map<String, String> connectionProperties
) {
}

