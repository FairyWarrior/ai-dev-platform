package com.aidevplatform.controller;

import com.aidevplatform.dto.request.CodeGenRequest;
import com.aidevplatform.dto.request.CodeOptimizeRequest;
import com.aidevplatform.service.ai.CodeGenAiService;
import com.aidevplatform.service.document.DocumentParserService;
import com.aidevplatform.service.project.FileService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/codegen")
public class CodeGenController {

    private final CodeGenAiService codeGenAiService;
    private final DocumentParserService documentParserService;
    private final FileService fileService;

    public CodeGenController(CodeGenAiService codeGenAiService,
                             DocumentParserService documentParserService,
                             FileService fileService) {
        this.codeGenAiService = codeGenAiService;
        this.documentParserService = documentParserService;
        this.fileService = fileService;
    }

    @PostMapping(value = "/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateCode(@Valid @RequestBody CodeGenRequest request) {
        return codeGenAiService.generateCode(request);
    }

    @PostMapping(value = "/optimize", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> optimizeCode(@Valid @RequestBody CodeOptimizeRequest request) {
        return codeGenAiService.optimizeCode(request);
    }

    @PostMapping("/upload-document")
    public ResponseEntity<Map<String, String>> uploadDocument(@RequestParam("file") MultipartFile file) {
        String text = documentParserService.parseDocument(file);
        return ResponseEntity.ok(Map.of("extractedText", text));
    }

    @PostMapping("/apply")
    public ResponseEntity<Map<String, String>> applyCode(
            @RequestParam Long projectId,
            @RequestParam String filePath,
            @RequestBody String content) {
        fileService.writeFile(projectId, filePath, content);
        return ResponseEntity.ok(Map.of("status", "success", "filePath", filePath));
    }
}
