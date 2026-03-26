package com.aidevplatform.service.execution;

import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProcessRegistry {

    private final Map<String, Process> processes = new ConcurrentHashMap<>();

    public void register(String executionId, Process process) {
        processes.put(executionId, process);
    }

    public Process get(String executionId) {
        return processes.get(executionId);
    }

    public boolean stop(String executionId) {
        Process process = processes.remove(executionId);
        if (process != null && process.isAlive()) {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly();
            return true;
        }
        return false;
    }

    public void remove(String executionId) {
        processes.remove(executionId);
    }

    public boolean isRunning(String executionId) {
        Process p = processes.get(executionId);
        return p != null && p.isAlive();
    }

    @PreDestroy
    public void cleanup() {
        processes.forEach((id, process) -> {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }
        });
        processes.clear();
    }
}
