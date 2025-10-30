package com.example.rag.api.controller;

import com.example.rag.application.command.CreateKnowledgeBaseCommand;
import com.example.rag.application.command.UpsertDocumentCommand;
import com.example.rag.application.command.VectorSearchCommand;
import com.example.rag.application.command.VectorStoreBindingCommand;
import com.example.rag.application.dto.KnowledgeBaseView;
import com.example.rag.application.dto.VectorSearchResultView;
import com.example.rag.application.service.KnowledgeBaseApplicationService;
import com.example.rag.domain.vector.VectorStoreType;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/knowledge-bases")
public class KnowledgeBaseController {

    private final KnowledgeBaseApplicationService service;

    public KnowledgeBaseController(KnowledgeBaseApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<KnowledgeBaseResponse> createKnowledgeBase(@Valid @RequestBody CreateKnowledgeBaseRequest request) {
        CreateKnowledgeBaseCommand command = new CreateKnowledgeBaseCommand(
                request.name(),
                request.description(),
                request.defaultVectorStoreType(),
                request.vectorBindings().stream()
                        .map(this::toCommand)
                        .toList()
        );

        KnowledgeBaseView view = service.createKnowledgeBase(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(view));
    }

    @GetMapping("/{id}")
    public KnowledgeBaseResponse getKnowledgeBase(@PathVariable UUID id) {
        KnowledgeBaseView view = service.getKnowledgeBase(id);
        return toResponse(view);
    }

    @GetMapping
    public List<KnowledgeBaseResponse> listKnowledgeBases() {
        return service.listKnowledgeBases().stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<Void> upsertDocument(
            @PathVariable UUID id,
            @Valid @RequestBody UpsertDocumentRequest request
    ) {
        service.upsertDocument(new UpsertDocumentCommand(
                id,
                request.documentId(),
                toFloatList(request.embedding()),
                request.content(),
                request.metadata(),
                request.vectorStoreType()
        ));

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/search")
    public VectorSearchResponse search(
            @PathVariable UUID id,
            @Valid @RequestBody VectorSearchRequest request
    ) {
        VectorSearchCommand command = new VectorSearchCommand(
                id,
                toFloatList(request.embedding()),
                request.topK(),
                request.filters(),
                request.vectorStoreType()
        );

        VectorSearchResultView result = service.search(command);
        return toResponse(result);
    }

    private VectorStoreBindingCommand toCommand(VectorStoreBindingRequest request) {
        return new VectorStoreBindingCommand(
                request.type(),
                request.collectionName(),
                request.connectionProperties()
        );
    }

    private KnowledgeBaseResponse toResponse(KnowledgeBaseView view) {
        List<KnowledgeBaseResponse.VectorBindingResponse> bindings = view.vectorBindings().stream()
                .map(binding -> new KnowledgeBaseResponse.VectorBindingResponse(
                        binding.type(),
                        binding.collectionName(),
                        binding.connectionProperties()
                ))
                .toList();

        return new KnowledgeBaseResponse(
                view.id(),
                view.name(),
                view.description(),
                view.defaultVectorStoreType(),
                bindings
        );
    }

    private VectorSearchResponse toResponse(VectorSearchResultView result) {
        var matches = result.matches().stream()
                .map(match -> new VectorSearchResponse.DocumentMatchResponse(
                        match.documentId(),
                        match.score(),
                        match.snippet(),
                        match.metadata()
                ))
                .toList();

        return new VectorSearchResponse(result.vectorStoreType(), matches);
    }

    private List<Float> toFloatList(List<Double> embedding) {
        return embedding.stream()
                .map(Double::floatValue)
                .toList();
    }
}

