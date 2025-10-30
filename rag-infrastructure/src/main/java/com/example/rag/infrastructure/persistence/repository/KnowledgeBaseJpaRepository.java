package com.example.rag.infrastructure.persistence.repository;

import com.example.rag.infrastructure.persistence.entity.KnowledgeBaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface KnowledgeBaseJpaRepository extends JpaRepository<KnowledgeBaseEntity, UUID> {
}

