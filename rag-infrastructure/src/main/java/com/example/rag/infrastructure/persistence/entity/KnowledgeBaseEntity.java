package com.example.rag.infrastructure.persistence.entity;

import com.example.rag.domain.vector.VectorStoreType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "knowledge_bases")
public class KnowledgeBaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "default_vector_store_type", nullable = false, length = 40)
    private VectorStoreType defaultVectorStoreType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "knowledge_base_vector_bindings",
            joinColumns = @JoinColumn(name = "knowledge_base_id")
    )
    private List<VectorBindingEmbeddable> vectorBindings = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public VectorStoreType getDefaultVectorStoreType() {
        return defaultVectorStoreType;
    }

    public void setDefaultVectorStoreType(VectorStoreType defaultVectorStoreType) {
        this.defaultVectorStoreType = defaultVectorStoreType;
    }

    public List<VectorBindingEmbeddable> getVectorBindings() {
        return vectorBindings;
    }

    public void setVectorBindings(List<VectorBindingEmbeddable> vectorBindings) {
        this.vectorBindings = vectorBindings;
    }
}

