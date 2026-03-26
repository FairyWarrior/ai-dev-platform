package com.aidevplatform.service.execution;

import com.aidevplatform.dto.request.ExecutionRequest;
import com.aidevplatform.dto.response.ExecutionResponse;
import com.aidevplatform.service.project.ProjectService;
import com.aidevplatform.websocket.ExecutionWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutionService {

    private static final Logger log = LoggerFactory.getLogger(CodeExecutionService.class);

    private final ProcessRegistry processRegistry;
    private final ProjectService projectService;
    private final ExecutionWebSocketHandler wsHandler;
    private final int timeoutSeconds;

    public CodeExecutionService(ProcessRegistry processRegistry,
                                ProjectService projectService,
                                ExecutionWebSocketHandler wsHandler,
                                @Value("${app.execution.timeout-seconds:300}") int timeoutSeconds) {
        this.processRegistry = processRegistry;
        this.projectService = projectService;
        this.wsHandler = wsHandler;
        this.timeoutSeconds = timeoutSeconds;
    }

    public ExecutionResponse startExecution(ExecutionRequest request) {
        String executionId = UUID.randomUUID().toString();
        String workspacePath = projectService.getWorkspacePath(request.getProjectId());

        String[] command = buildCommand(request, workspacePath);
        executeAsync(executionId, command, Paths.get(workspacePath));

        return ExecutionResponse.builder()
                .executionId(executionId)
                .status("RUNNING")
                .build();
    }

    @Async("executionTaskExecutor")
    public void executeAsync(String executionId, String[] command, Path workDir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command)
                    .directory(workDir.toFile())
                    .redirectErrorStream(true);

            Process process = pb.start();
            processRegistry.register(executionId, process);

            wsHandler.sendMessage(executionId, "{\"type\":\"status\",\"data\":\"RUNNING\"}");

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    wsHandler.sendMessage(executionId,
                            "{\"type\":\"stdout\",\"data\":\"" + escapeJson(line) + "\"}");
                }
            }

            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                wsHandler.sendMessage(executionId,
                        "{\"type\":\"stderr\",\"data\":\"Process timed out after " + timeoutSeconds + " seconds\"}");
            }

            int exitCode = process.exitValue();
            wsHandler.sendMessage(executionId,
                    "{\"type\":\"exit\",\"code\":" + exitCode + "}");

        } catch (Exception e) {
            log.error("Execution failed: {}", executionId, e);
            wsHandler.sendMessage(executionId,
                    "{\"type\":\"stderr\",\"data\":\"" + escapeJson(e.getMessage()) + "\"}");
            wsHandler.sendMessage(executionId,
                    "{\"type\":\"exit\",\"code\":-1}");
        } finally {
            processRegistry.remove(executionId);
        }
    }

    public boolean stopExecution(String executionId) {
        return processRegistry.stop(executionId);
    }

    public ExecutionResponse getStatus(String executionId) {
        boolean running = processRegistry.isRunning(executionId);
        return ExecutionResponse.builder()
                .executionId(executionId)
                .status(running ? "RUNNING" : "STOPPED")
                .build();
    }

    private String[] buildCommand(ExecutionRequest request, String workspacePath) {
        if (request.getCommand() != null && !request.getCommand().isBlank()) {
            // Split user-provided command
            return request.getCommand().split("\\s+");
        }

        String language = request.getLanguage() != null ? request.getLanguage().toLowerCase() : "java";
        String entry = request.getEntryPoint() != null ? request.getEntryPoint() : "";

        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        return switch (language) {
            case "java" -> {
                if (Paths.get(workspacePath, "pom.xml").toFile().exists()) {
                    yield isWindows
                            ? new String[]{"cmd", "/c", "mvn", "compile", "exec:java"}
                            : new String[]{"mvn", "compile", "exec:java"};
                }
                yield new String[]{"java", entry};
            }
            case "python" -> new String[]{"python", entry.isEmpty() ? "main.py" : entry};
            case "javascript", "node" -> {
                if (Paths.get(workspacePath, "package.json").toFile().exists()) {
                    yield isWindows
                            ? new String[]{"cmd", "/c", "npm", "start"}
                            : new String[]{"npm", "start"};
                }
                yield new String[]{"node", entry.isEmpty() ? "index.js" : entry};
            }
            default -> new String[]{"echo", "Unsupported language: " + language};
        };
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
