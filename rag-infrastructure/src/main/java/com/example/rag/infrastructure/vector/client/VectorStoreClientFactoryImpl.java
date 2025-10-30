package com.example.rag.infrastructure.vector.client;

import com.example.rag.domain.model.VectorStoreBinding;
import com.example.rag.domain.vector.VectorStoreClient;
import com.example.rag.domain.vector.VectorStoreClientFactory;
import com.example.rag.domain.vector.VectorStoreType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class VectorStoreClientFactoryImpl implements VectorStoreClientFactory {

    private static final Logger logger = LoggerFactory.getLogger(VectorStoreClientFactoryImpl.class);

    private final Map<VectorStoreType, RegisteredVectorStoreClient> registry;

    public VectorStoreClientFactoryImpl(List<RegisteredVectorStoreClient> clients) {
        this.registry = new EnumMap<>(VectorStoreType.class);
        clients.forEach(client -> registry.put(client.type(), client));
    }

    @Override
    public VectorStoreClient getClient(VectorStoreBinding binding) {
        RegisteredVectorStoreClient client = registry.get(binding.type());
        if (client == null) {
            throw new IllegalArgumentException("No vector client registered for type " + binding.type());
        }
        logger.debug("Resolved vector client {} for collection {}", binding.type(), binding.collectionName());
        return client;
    }
}

