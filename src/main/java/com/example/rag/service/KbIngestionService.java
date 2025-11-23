package com.example.rag.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.example.rag.model.KbMetadata;
import com.example.rag.repository.KbMetadataRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KbIngestionService {

    private final KbMetadataRepository kbMetadataRepository;
    private final ElasticsearchClient esClient;
    private final KbMigrationService kbMigrationService;

    private static final String SHARED_WRITE_ALIAS = "shared_kb_write_alias";

    @org.springframework.beans.factory.annotation.Value("${rag.migration.threshold:100000}")
    private long migrationThreshold;

    @Data
    public static class Document {
        private String id;
        private String content;
        private List<Double> vector;
    }

    @Transactional
    public void ingestDocument(String kbId, Document doc) throws IOException {
        // 1. Check KbMetadata repository
        KbMetadata metadata = kbMetadataRepository.findById(kbId).orElseGet(() -> {
            log.info("Creating new KB metadata for {}", kbId);
            return KbMetadata.builder()
                    .kbId(kbId)
                    .indexPolicy(KbMetadata.IndexPolicy.SHARED)
                    .physicalIndex(SHARED_WRITE_ALIAS)
                    .status(KbMetadata.KbStatus.ACTIVE)
                    .docCount(0L)
                    .build();
        });

        // 2. Status Check
        if (metadata.getStatus() == KbMetadata.KbStatus.MIGRATING) {
            throw new RuntimeException("KB " + kbId + " is currently migrating. Writes are blocked.");
        }

        // 3. Ingest to Elasticsearch
        // Note: For SHARED policy, we use the alias. For DEDICATED, we use the physical
        // index.
        String targetIndex = metadata.getPhysicalIndex();

        esClient.index(i -> i
                .index(targetIndex)
                .id(doc.getId())
                .routing(kbId) // Mandatory routing
                .document(new EsDocument(kbId, doc.getContent(), doc.getVector())));

        // 4. Update doc count and check for migration
        metadata.setDocCount(metadata.getDocCount() + 1);
        kbMetadataRepository.save(metadata);

        if (metadata.getIndexPolicy() == KbMetadata.IndexPolicy.SHARED && metadata.getDocCount() > migrationThreshold) {
            log.info("KB {} exceeded threshold ({}). Triggering migration.", kbId, metadata.getDocCount());
            kbMigrationService.promoteToDedicated(kbId);
        }
    }

    @Data
    @RequiredArgsConstructor
    private static class EsDocument {
        private final String kb_id;
        private final String content;
        private final List<Double> vector;
    }
}
