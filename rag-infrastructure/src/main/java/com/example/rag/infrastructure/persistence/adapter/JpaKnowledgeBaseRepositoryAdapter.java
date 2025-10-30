package com.example.rag.infrastructure.persistence.adapter;

import com.example.rag.domain.model.KnowledgeBase;
import com.example.rag.domain.model.VectorStoreBinding;
import com.example.rag.domain.repository.KnowledgeBaseRepository;
import com.example.rag.infrastructure.persistence.entity.KnowledgeBaseEntity;
import com.example.rag.infrastructure.persistence.entity.VectorBindingEmbeddable;
import com.example.rag.infrastructure.persistence.repository.KnowledgeBaseJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional
public class JpaKnowledgeBaseRepositoryAdapter implements KnowledgeBaseRepository {

    private final KnowledgeBaseJpaRepository jpaRepository;

    public JpaKnowledgeBaseRepositoryAdapter(KnowledgeBaseJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public KnowledgeBase save(KnowledgeBase knowledgeBase) {
        KnowledgeBaseEntity entity = toEntity(knowledgeBase);
        KnowledgeBaseEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<KnowledgeBase> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KnowledgeBase> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private KnowledgeBaseEntity toEntity(KnowledgeBase aggregate) {
        KnowledgeBaseEntity entity = new KnowledgeBaseEntity();
        entity.setId(aggregate.getId());
        entity.setName(aggregate.getName());
        entity.setDescription(aggregate.getDescription());
        entity.setDefaultVectorStoreType(aggregate.getDefaultVectorStoreType());

        List<VectorBindingEmbeddable> bindings = aggregate.getVectorStoreBindings().stream()
                .map(binding -> {
                    VectorBindingEmbeddable embeddable = new VectorBindingEmbeddable();
                    embeddable.setType(binding.type());
                    embeddable.setCollectionName(binding.collectionName());
                    embeddable.setConnectionProperties(binding.connectionProperties());
                    return embeddable;
                })
                .toList();
        entity.setVectorBindings(bindings);
        return entity;
    }

    private KnowledgeBase toDomain(KnowledgeBaseEntity entity) {
        List<VectorStoreBinding> bindings = entity.getVectorBindings().stream()
                .map(binding -> new VectorStoreBinding(
                        binding.getType(),
                        binding.getCollectionName(),
                        binding.getConnectionProperties()
                ))
                .toList();

        return new KnowledgeBase(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                bindings,
                entity.getDefaultVectorStoreType()
        );
    }
}

