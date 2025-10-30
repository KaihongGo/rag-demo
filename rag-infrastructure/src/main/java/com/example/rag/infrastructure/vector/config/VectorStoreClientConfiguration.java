package com.example.rag.infrastructure.vector.config;

import com.example.rag.domain.vector.VectorStoreType;
import com.example.rag.infrastructure.vector.client.InMemoryVectorStoreClient;
import com.example.rag.infrastructure.vector.client.RegisteredVectorStoreClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorStoreClientConfiguration {

    @Bean
    public RegisteredVectorStoreClient elasticsearchVectorStoreClient() {
        return new InMemoryVectorStoreClient(VectorStoreType.ELASTICSEARCH);
    }

    @Bean
    public RegisteredVectorStoreClient opensearchVectorStoreClient() {
        return new InMemoryVectorStoreClient(VectorStoreType.OPENSEARCH);
    }

    @Bean
    public RegisteredVectorStoreClient milvusVectorStoreClient() {
        return new InMemoryVectorStoreClient(VectorStoreType.MILVUS);
    }
}

