package com.example.rag.infrastructure.vector.client;

import com.example.rag.domain.vector.VectorStoreClient;
import com.example.rag.domain.vector.VectorStoreType;

public interface RegisteredVectorStoreClient extends VectorStoreClient {

    VectorStoreType type();
}

