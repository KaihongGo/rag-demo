package com.example.rag.repository;

import com.example.rag.model.KbMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KbMetadataRepository extends JpaRepository<KbMetadata, String> {
}
