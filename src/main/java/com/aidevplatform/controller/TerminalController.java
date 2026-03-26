package com.aidevplatform.controller;

import com.aidevplatform.dto.request.SSHConnectionRequest;
import com.aidevplatform.dto.request.TerminalCommandRequest;
import com.aidevplatform.entity.TerminalSession;
import com.aidevplatform.service.ai.CommandAiService;
import com.aidevplatform.service.project.ProjectService;
import com.aidevplatform.service.terminal.TerminalSessionManager;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/terminal")
public class TerminalController {

    private final TerminalSessionManager sessionManager;
    private final CommandAiService commandAiService;
    private final ProjectService projectService;

    public TerminalController(TerminalSessionManager sessionManager,
                              CommandAiService commandAiService,
                              ProjectService projectService) {
        this.sessionManager = sessionManager;
        this.commandAiService = commandAiService;
        this.projectService = projectService;
    }

    @PostMapping(value = "/ai-command", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> aiCommand(@RequestBody TerminalCommandRequest request) {
        return commandAiService.suggestCommand(request.getDescription(), null);
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<TerminalSession>> listSessions() {
        return ResponseEntity.ok(sessionManager.getActiveSessions());
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Map<String, String>> closeSession(@PathVariable String sessionId) {
        sessionManager.closeSession(sessionId);
        return ResponseEntity.ok(Map.of("status", "closed"));
    }
}
