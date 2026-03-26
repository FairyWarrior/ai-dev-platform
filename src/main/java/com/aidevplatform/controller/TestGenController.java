package com.aidevplatform.controller;

import com.aidevplatform.dto.request.TestGenRequest;
import com.aidevplatform.dto.response.TestResultResponse;
import com.aidevplatform.entity.TestResult;
import com.aidevplatform.repository.TestResultRepository;
import com.aidevplatform.service.ai.TestGenAiService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/testing")
public class TestGenController {

    private final TestGenAiService testGenAiService;
    private final TestResultRepository testResultRepository;

    public TestGenController(TestGenAiService testGenAiService,
                             TestResultRepository testResultRepository) {
        this.testGenAiService = testGenAiService;
        this.testResultRepository = testResultRepository;
    }

    @PostMapping(value = "/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> generateTests(@Valid @RequestBody TestGenRequest request) {
        return testGenAiService.generateTests(request);
    }

    @GetMapping("/results/{codeFileId}")
    public ResponseEntity<List<TestResultResponse>> getResults(@PathVariable Long codeFileId) {
        List<TestResultResponse> results = testResultRepository.findByCodeFileId(codeFileId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(results);
    }

    private TestResultResponse toResponse(TestResult tr) {
        return TestResultResponse.builder()
                .id(tr.getId())
                .testCode(tr.getTestCode())
                .framework(tr.getFramework())
                .passed(tr.getPassed())
                .failed(tr.getFailed())
                .total(tr.getTotal())
                .coveragePercent(tr.getCoveragePercent())
                .output(tr.getOutput())
                .executedAt(tr.getExecutedAt())
                .build();
    }
}
