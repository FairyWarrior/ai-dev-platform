package com.aidevplatform.controller;

import com.aidevplatform.dto.request.DiagnosisRequest;
import com.aidevplatform.service.ai.DiagnosisAiService;
import com.aidevplatform.service.project.FileService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/diagnosis")
public class DiagnosisController {

    private final DiagnosisAiService diagnosisAiService;
    private final FileService fileService;

    public DiagnosisController(DiagnosisAiService diagnosisAiService, FileService fileService) {
        this.diagnosisAiService = diagnosisAiService;
        this.fileService = fileService;
    }

    @PostMapping(value = "/analyze", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> analyze(@Valid @RequestBody DiagnosisRequest request) {
        return diagnosisAiService.analyze(request);
    }

    @PostMapping(value = "/suggest-fix", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> suggestFix(@Valid @RequestBody DiagnosisRequest request) {
        return diagnosisAiService.suggestFix(request);
    }

    @PostMapping("/apply-fix")
    public ResponseEntity<Map<String, String>> applyFix(
            @RequestParam Long projectId,
            @RequestParam String filePath,
            @RequestBody String fixedCode) {
        fileService.writeFile(projectId, filePath, fixedCode);
        return ResponseEntity.ok(Map.of("status", "success", "filePath", filePath));
    }
}
