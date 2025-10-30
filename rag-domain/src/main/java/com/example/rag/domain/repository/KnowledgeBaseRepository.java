package com.example.rag.domain.repository;

import com.example.rag.domain.model.KnowledgeBase;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KnowledgeBaseRepository {

    KnowledgeBase save(KnowledgeBase knowledgeBase);

    Optional<KnowledgeBase> findById(UUID id);

    List<KnowledgeBase> findAll();
}

