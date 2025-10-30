package com.example.rag.domain.vector;

import com.example.rag.domain.model.VectorStoreBinding;

public interface VectorStoreClientFactory {

    VectorStoreClient getClient(VectorStoreBinding binding);
}

