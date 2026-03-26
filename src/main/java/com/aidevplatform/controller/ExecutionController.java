package com.aidevplatform.controller;

import com.aidevplatform.dto.request.ExecutionRequest;
import com.aidevplatform.dto.response.ExecutionResponse;
import com.aidevplatform.service.execution.CodeExecutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/execution")
public class ExecutionController {

    private final CodeExecutionService executionService;

    public ExecutionController(CodeExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping("/run")
    public ResponseEntity<ExecutionResponse> run(@RequestBody ExecutionRequest request) {
        return ResponseEntity.ok(executionService.startExecution(request));
    }

    @PostMapping("/stop/{executionId}")
    public ResponseEntity<Map<String, Object>> stop(@PathVariable String executionId) {
        boolean stopped = executionService.stopExecution(executionId);
        return ResponseEntity.ok(Map.of("success", stopped));
    }

    @GetMapping("/status/{executionId}")
    public ResponseEntity<ExecutionResponse> status(@PathVariable String executionId) {
        return ResponseEntity.ok(executionService.getStatus(executionId));
    }
}
