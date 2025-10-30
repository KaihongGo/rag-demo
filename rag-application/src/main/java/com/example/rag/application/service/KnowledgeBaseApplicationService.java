package com.example.rag.application.service;

import com.example.rag.application.command.CreateKnowledgeBaseCommand;
import com.example.rag.application.command.UpsertDocumentCommand;
import com.example.rag.application.command.VectorSearchCommand;
import com.example.rag.application.command.VectorStoreBindingCommand;
import com.example.rag.application.dto.KnowledgeBaseView;
import com.example.rag.application.dto.VectorSearchResultView;
import com.example.rag.application.exception.KnowledgeBaseNotFoundException;
import com.example.rag.domain.model.KnowledgeBase;
import com.example.rag.domain.model.VectorStoreBinding;
import com.example.rag.domain.repository.KnowledgeBaseRepository;
import com.example.rag.domain.vector.VectorDocument;
import com.example.rag.domain.vector.VectorQuery;
import com.example.rag.domain.vector.VectorSearchResult;
import com.example.rag.domain.vector.VectorStoreClient;
import com.example.rag.domain.vector.VectorStoreClientFactory;
import com.example.rag.domain.vector.VectorStoreType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class KnowledgeBaseApplicationService {

    private final KnowledgeBaseRepository repository;
    private final VectorStoreClientFactory vectorStoreClientFactory;

    public KnowledgeBaseApplicationService(
            KnowledgeBaseRepository repository,
            VectorStoreClientFactory vectorStoreClientFactory
    ) {
        this.repository = repository;
        this.vectorStoreClientFactory = vectorStoreClientFactory;
    }

    public KnowledgeBaseView createKnowledgeBase(CreateKnowledgeBaseCommand command) {
        if (command.vectorBindings().isEmpty()) {
            throw new IllegalArgumentException("At least one vector binding is required");
        }

        List<VectorStoreBinding> bindings = command.vectorBindings().stream()
                .map(this::toDomainBinding)
                .toList();

        KnowledgeBase aggregate = new KnowledgeBase(
                null,
                command.name(),
                command.description(),
                bindings,
                command.defaultVectorStoreType()
        );

        KnowledgeBase persisted = repository.save(aggregate);
        return toView(persisted);
    }

    @Transactional(readOnly = true)
    public KnowledgeBaseView getKnowledgeBase(UUID id) {
        return repository.findById(id)
                .map(this::toView)
                .orElseThrow(() -> new KnowledgeBaseNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<KnowledgeBaseView> listKnowledgeBases() {
        return repository.findAll().stream()
                .map(this::toView)
                .toList();
    }

    public void upsertDocument(UpsertDocumentCommand command) {
        KnowledgeBase knowledgeBase = repository.findById(command.knowledgeBaseId())
                .orElseThrow(() -> new KnowledgeBaseNotFoundException(command.knowledgeBaseId()));

        VectorStoreType type = resolveVectorStoreType(command.vectorStoreType(), knowledgeBase);
        VectorStoreBinding binding = knowledgeBase.resolveBinding(type);
        VectorStoreClient client = vectorStoreClientFactory.getClient(binding);

        client.upsert(new VectorDocument(
                command.documentId(),
                command.embedding(),
                command.content(),
                command.metadata()
        ));
    }

    @Transactional(readOnly = true)
    public VectorSearchResultView search(VectorSearchCommand command) {
        KnowledgeBase knowledgeBase = repository.findById(command.knowledgeBaseId())
                .orElseThrow(() -> new KnowledgeBaseNotFoundException(command.knowledgeBaseId()));

        VectorStoreType type = resolveVectorStoreType(command.vectorStoreType(), knowledgeBase);
        VectorStoreBinding binding = knowledgeBase.resolveBinding(type);
        VectorStoreClient client = vectorStoreClientFactory.getClient(binding);

        VectorSearchResult result = client.search(new VectorQuery(
                command.embedding(),
                command.topK(),
                command.filters()
        ));

        return toView(type, result);
    }

    private VectorStoreType resolveVectorStoreType(VectorStoreType requested, KnowledgeBase knowledgeBase) {
        return requested != null ? requested : knowledgeBase.getDefaultVectorStoreType();
    }

    private VectorStoreBinding toDomainBinding(VectorStoreBindingCommand command) {
        return new VectorStoreBinding(
                command.type(),
                command.collectionName(),
                command.connectionProperties()
        );
    }

    private KnowledgeBaseView toView(KnowledgeBase knowledgeBase) {
        List<KnowledgeBaseView.VectorBindingView> bindings = knowledgeBase.getVectorStoreBindings().stream()
                .map(binding -> new KnowledgeBaseView.VectorBindingView(
                        binding.type(),
                        binding.collectionName(),
                        binding.connectionProperties()
                ))
                .toList();

        return new KnowledgeBaseView(
                knowledgeBase.getId(),
                knowledgeBase.getName(),
                knowledgeBase.getDescription(),
                knowledgeBase.getDefaultVectorStoreType(),
                bindings
        );
    }

    private VectorSearchResultView toView(VectorStoreType type, VectorSearchResult result) {
        var matches = result.matches().stream()
                .map(match -> new VectorSearchResultView.DocumentMatchView(
                        match.documentId(),
                        match.score(),
                        match.snippet(),
                        match.metadata()
                ))
                .toList();

        return new VectorSearchResultView(type, matches);
    }
}

