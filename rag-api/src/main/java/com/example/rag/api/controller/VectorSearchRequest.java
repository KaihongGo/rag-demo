package com.example.rag.api.controller;

import com.example.rag.domain.vector.VectorStoreType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record VectorSearchRequest(
        @NotEmpty List<Double> embedding,
        @Min(1) int topK,
        Map<String, String> filters,
        VectorStoreType vectorStoreType
) {
}

