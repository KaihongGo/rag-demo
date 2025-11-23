package com.example.rag.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.ReindexResponse;
import com.example.rag.model.KbMetadata;
import com.example.rag.repository.KbMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class KbMigrationService {

    private final KbMetadataRepository kbMetadataRepository;
    private final ElasticsearchClient esClient;

    @Async
    @Transactional
    public void promoteToDedicated(String kbId) {
        log.info("Starting promotion for KB: {}", kbId);

        // 1. Lock: Update DB status to MIGRATING
        KbMetadata metadata = kbMetadataRepository.findById(kbId)
                .orElseThrow(() -> new RuntimeException("KB not found: " + kbId));

        if (metadata.getStatus() == KbMetadata.KbStatus.MIGRATING) {
            log.warn("KB {} is already migrating", kbId);
            return;
        }

        metadata.setStatus(KbMetadata.KbStatus.MIGRATING);
        kbMetadataRepository.save(metadata);

        String oldIndex = metadata.getPhysicalIndex();
        String newIndex = "dedicated_kb_" + kbId;

        try {
            // 2. Create Index: Create a new index dedicated_kb_{kbId}
            // Settings: 1 shard, 0 replicas for speed (as per requirements)
            log.info("Creating dedicated index: {}", newIndex);
            esClient.indices().create(c -> c
                    .index(newIndex)
                    .settings(s -> s
                            .numberOfShards("1")
                            .numberOfReplicas("0")
                    )
                    .mappings(m -> m
                            .properties("content", p -> p.text(t -> t))
                            .properties("vector", p -> p.denseVector(d -> d.dims(128).index(true).similarity("cosine")))
                    )
            );

            // 3. Reindex: Use the ES Reindex API
            log.info("Reindexing from {} to {}", oldIndex, newIndex);
            ReindexResponse response = esClient.reindex(r -> r
                    .source(s -> s
                            .index(oldIndex)
                            .query(q -> q
                                    .term(t -> t
                                            .field("kb_id")
                                            .value(kbId)
                                    )
                            )
                    )
                    .dest(d -> d
                            .index(newIndex)
                    )
                    .waitForCompletion(true)
            );

            if (response.failures().size() > 0) {
                throw new RuntimeException("Reindex failed with " + response.failures().size() + " failures");
            }
            log.info("Reindex completed. Created {} documents", response.created());

            // 4. Switch & Unlock: Update DB
            metadata.setPhysicalIndex(newIndex);
            metadata.setIndexPolicy(KbMetadata.IndexPolicy.DEDICATED);
            metadata.setStatus(KbMetadata.KbStatus.ACTIVE);
            kbMetadataRepository.save(metadata);
            log.info("KB {} promoted to DEDICATED policy on index {}", kbId, newIndex);

            // 5. Cleanup: Asynchronously call delete_by_query on the old shared index
            cleanupOldDocs(oldIndex, kbId);

        } catch (Exception e) {
            log.error("Migration failed for KB {}", kbId, e);
            // Revert status on failure
            metadata.setStatus(KbMetadata.KbStatus.ACTIVE);
            kbMetadataRepository.save(metadata);
            // Ideally, we should also delete the partially created new index
        }
    }

    @Async
    public void cleanupOldDocs(String index, String kbId) {
        log.info("Cleaning up documents for KB {} from index {}", kbId, index);
        try {
            esClient.deleteByQuery(d -> d
                    .index(index)
                    .query(q -> q
                            .term(t -> t
                                    .field("kb_id")
                                    .value(kbId)
                            )
                    )
            );
        } catch (IOException e) {
            log.error("Failed to cleanup old documents for KB {}", kbId, e);
        }
    }
}
