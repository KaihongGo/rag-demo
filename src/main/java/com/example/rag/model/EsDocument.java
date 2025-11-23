package com.example.rag.model;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor
public class EsDocument {
    private final String kb_id;
    private final String content;
    private final List<Double> vector;
}
