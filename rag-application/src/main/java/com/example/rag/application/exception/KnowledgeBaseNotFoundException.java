package com.example.rag.application.exception;

import java.util.UUID;

public class KnowledgeBaseNotFoundException extends RuntimeException {

    public KnowledgeBaseNotFoundException(UUID id) {
        super("Knowledge base %s not found".formatted(id));
    }
}

