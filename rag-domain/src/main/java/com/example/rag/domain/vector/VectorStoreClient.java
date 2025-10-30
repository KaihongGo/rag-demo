package com.example.rag.domain.vector;

public interface VectorStoreClient {

    VectorSearchResult search(VectorQuery query);

    void upsert(VectorDocument document);

    void delete(String documentId);
}

