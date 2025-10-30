package com.example.rag.infrastructure.vector.client;

import com.example.rag.domain.vector.VectorDocument;
import com.example.rag.domain.vector.VectorDocumentMatch;
import com.example.rag.domain.vector.VectorQuery;
import com.example.rag.domain.vector.VectorSearchResult;
import com.example.rag.domain.vector.VectorStoreType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryVectorStoreClient implements RegisteredVectorStoreClient {

    private static final Logger logger = LoggerFactory.getLogger(InMemoryVectorStoreClient.class);

    private final Map<String, VectorDocument> storage = new ConcurrentHashMap<>();
    private final VectorStoreType type;

    public InMemoryVectorStoreClient() {
        this(VectorStoreType.ELASTICSEARCH);
    }

    public InMemoryVectorStoreClient(VectorStoreType type) {
        this.type = type;
    }

    @Override
    public VectorSearchResult search(VectorQuery query) {
        var matches = storage.values().stream()
                .map(doc -> {
                    double score = VectorMath.cosineSimilarity(doc.embedding(), query.embedding());
                    return new VectorDocumentMatch(
                            doc.documentId(),
                            score,
                            snippet(doc.content()),
                            doc.metadata()
                    );
                })
                .sorted(Comparator.comparingDouble(VectorDocumentMatch::score).reversed())
                .limit(query.topK())
                .collect(Collectors.toList());

        logger.debug("Vector search on {} produced {} matches", type, matches.size());
        return new VectorSearchResult(matches);
    }

    @Override
    public void upsert(VectorDocument document) {
        storage.put(document.documentId(), document);
        logger.debug("Upserted document {} into {}", document.documentId(), type);
    }

    @Override
    public void delete(String documentId) {
        storage.remove(documentId);
        logger.debug("Deleted document {} from {}", documentId, type);
    }

    @Override
    public VectorStoreType type() {
        return type;
    }

    private String snippet(String content) {
        if (content == null) {
            return "";
        }
        content = content.strip();
        if (content.length() <= 140) {
            return content;
        }
        return content.substring(0, 137) + "...";
    }
}
