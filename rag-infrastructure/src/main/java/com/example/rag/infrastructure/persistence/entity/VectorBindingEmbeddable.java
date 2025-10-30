package com.example.rag.infrastructure.persistence.entity;

import com.example.rag.domain.vector.VectorStoreType;
import com.example.rag.infrastructure.persistence.converter.StringMapConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Map;

@Embeddable
public class VectorBindingEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "vector_store_type", nullable = false, length = 40)
    private VectorStoreType type;

    @Column(name = "collection_name", nullable = false, length = 255)
    private String collectionName;

    @Convert(converter = StringMapConverter.class)
    @Column(name = "connection_properties", columnDefinition = "text")
    private Map<String, String> connectionProperties;

    public VectorStoreType getType() {
        return type;
    }

    public void setType(VectorStoreType type) {
        this.type = type;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public Map<String, String> getConnectionProperties() {
        return connectionProperties;
    }

    public void setConnectionProperties(Map<String, String> connectionProperties) {
        this.connectionProperties = connectionProperties;
    }
}

