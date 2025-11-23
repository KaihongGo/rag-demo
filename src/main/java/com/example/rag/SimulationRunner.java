package com.example.rag;

import com.example.rag.model.Document;
import com.example.rag.service.KbIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SimulationRunner implements CommandLineRunner {

    private final KbIngestionService ingestionService;

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting Simulation...");

        String kbId = "demo-kb-" + UUID.randomUUID().toString().substring(0, 8);
        log.info("Created KB ID: {}", kbId);

        // Simulate ingestion
        // We set the threshold to 10 in application.properties for this demo to trigger
        // migration quickly
        int docsToIngest = 15;

        for (int i = 0; i < docsToIngest; i++) {
            Document doc = new Document();
            doc.setId("doc-" + i);
            doc.setContent("This is document number " + i);
            doc.setVector(Collections.nCopies(128, 0.1)); // Dummy vector

            try {
                ingestionService.ingestDocument(kbId, doc);
                log.info("Ingested doc {}", i);
                Thread.sleep(100); // Small delay
            } catch (Exception e) {
                log.error("Ingestion failed for doc {}", i, e);
            }
        }

        log.info("Simulation completed. Check logs for migration status.");
    }
}
