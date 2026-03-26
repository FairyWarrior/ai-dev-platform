package com.aidevplatform.controller;

import com.aidevplatform.dto.request.DocGenRequest;
import com.aidevplatform.dto.response.DocumentResponse;
import com.aidevplatform.entity.GeneratedDocument;
import com.aidevplatform.repository.GeneratedDocumentRepository;
import com.aidevplatform.service.ai.DocGenAiService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/docs")
public class DocGenController {

    private final DocGenAiService docGenAiService;
    private final GeneratedDocumentRepository documentRepository;

    public DocGenController(DocGenAiService docGenAiService,
                            GeneratedDocumentRepository documentRepository) {
        this.docGenAiService = docGenAiService;
        this.documentRepository = documentRepository;
    }

    @PostMapping(value = "/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateDoc(@RequestBody DocGenRequest request) {
        return docGenAiService.generateDocument(request);
    }

    @GetMapping("/list/{projectId}")
    public ResponseEntity<List<DocumentResponse>> listDocs(@PathVariable Long projectId) {
        List<DocumentResponse> docs = documentRepository.findByProjectId(projectId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(docs);
    }

    @GetMapping("/{docId}")
    public ResponseEntity<DocumentResponse> getDoc(@PathVariable Long docId) {
        return documentRepository.findById(docId)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/save")
    public ResponseEntity<DocumentResponse> saveDoc(@RequestBody DocumentResponse request) {
        GeneratedDocument doc = GeneratedDocument.builder()
                .projectId(request.getProjectId())
                .title(request.getTitle())
                .type(request.getType())
                .content(request.getContent())
                .format(request.getFormat())
                .build();
        return ResponseEntity.ok(toResponse(documentRepository.save(doc)));
    }

    private DocumentResponse toResponse(GeneratedDocument doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .projectId(doc.getProjectId())
                .title(doc.getTitle())
                .type(doc.getType())
                .content(doc.getContent())
                .format(doc.getFormat())
                .createdAt(doc.getCreatedAt())
                .build();
    }
}
