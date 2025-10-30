package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record UpsertDocumentRequest(
        @NotBlank String documentId,
        @NotEmpty List<Double> embedding,
        String content,
        Map<String, String> metadata,
        VectorStoreType vectorStoreType
) {
}

