package com.example.rag.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;

import co.elastic.clients.elasticsearch.ilm.Phase;
import co.elastic.clients.elasticsearch.ilm.Phases;
import co.elastic.clients.json.JsonData;
import java.util.Map;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class EsIndexSetupService {

        private final ElasticsearchClient esClient;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.policy-name}")
        private String policyName;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.template-name}")
        private String templateName;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.index-pattern}")
        private String indexPattern;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.write-alias}")
        private String writeAlias;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.bootstrap-index}")
        private String bootstrapIndex;

        @org.springframework.beans.factory.annotation.Value("${app.elasticsearch.vector-dims}")
        private int vectorDims;

        @PostConstruct
        public void init() {
                try {
                        setupIlmPolicy();
                        setupComponentTemplate();
                        setupIndexTemplate();
                        bootstrapIndex();
                } catch (IOException e) {
                        log.error("Failed to setup Elasticsearch indices", e);
                        throw new RuntimeException(e);
                }
        }

        private void setupIlmPolicy() throws IOException {
                log.info("Setting up ILM policy: {}", policyName);
                esClient.ilm().putLifecycle(r -> r
                                .name(policyName)
                                .policy(p -> p
                                                .phases(Phases.of(ph -> ph
                                                                .hot(Phase.of(h -> h
                                                                                .actions(JsonData.of(Map.of(
                                                                                                "rollover", Map.of(
                                                                                                                "max_primary_shard_size",
                                                                                                                "30gb",
                                                                                                                "max_docs",
                                                                                                                20000000L))))))))));
        }

        private void setupComponentTemplate() throws IOException {
                log.info("Setting up Component Template: {}", templateName);
                // Using putComponentTemplate for reusable settings/mappings
                esClient.cluster().putComponentTemplate(r -> r
                                .name(templateName)
                                .template(t -> t
                                                .settings(s -> s
                                                                .numberOfShards("2")
                                                                .numberOfReplicas("1")
                                                                .lifecycle(l -> l
                                                                                .name(policyName)
                                                                                .rolloverAlias(writeAlias)))
                                                .mappings(m -> m
                                                                .routing(rt -> rt.required(true))
                                                                .properties("kb_id", p -> p.keyword(k -> k))
                                                                .properties("content", p -> p.text(tx -> tx))
                                                                // Simple vector field for demo
                                                                .properties("vector", p -> p.denseVector(
                                                                                d -> d.dims(vectorDims).index(true)
                                                                                                .similarity(
                                                                                                                "cosine"))))));
        }

        private void setupIndexTemplate() throws IOException {
                log.info("Setting up Index Template for pattern: {}", indexPattern);
                esClient.indices().putIndexTemplate(r -> r
                                .name("kb_shared_index_template")
                                .indexPatterns(Collections.singletonList(indexPattern))
                                .composedOf(Collections.singletonList(templateName)));
        }

        private void bootstrapIndex() throws IOException {
                boolean exists = esClient.indices().exists(e -> e.index(bootstrapIndex)).value();
                if (!exists) {
                        log.info("Bootstrapping index: {}", bootstrapIndex);
                        esClient.indices().create(c -> c
                                        .index(bootstrapIndex)
                                        .aliases(writeAlias, a -> a.isWriteIndex(true)));
                } else {
                        log.info("Bootstrap index {} already exists", bootstrapIndex);
                }
        }
}
