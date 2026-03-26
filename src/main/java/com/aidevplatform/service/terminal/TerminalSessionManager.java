package com.aidevplatform.service.terminal;

import com.aidevplatform.entity.TerminalSession;
import com.aidevplatform.repository.TerminalSessionRepository;
import com.jcraft.jsch.ChannelShell;
import com.jcraft.jsch.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TerminalSessionManager {

    private static final Logger log = LoggerFactory.getLogger(TerminalSessionManager.class);

    private final TerminalSessionRepository sessionRepository;
    private final LocalTerminalService localTerminalService;
    private final SSHTerminalService sshTerminalService;

    // In-memory session tracking
    private final Map<String, Process> localProcesses = new ConcurrentHashMap<>();
    private final Map<String, Session> sshSessions = new ConcurrentHashMap<>();
    private final Map<String, ChannelShell> sshChannels = new ConcurrentHashMap<>();

    public TerminalSessionManager(TerminalSessionRepository sessionRepository,
                                  LocalTerminalService localTerminalService,
                                  SSHTerminalService sshTerminalService) {
        this.sessionRepository = sessionRepository;
        this.localTerminalService = localTerminalService;
        this.sshTerminalService = sshTerminalService;
    }

    public String createLocalSession(Long projectId, String workingDirectory, WebSocketSession wsSession) {
        try {
            Process process = localTerminalService.createTerminalProcess(workingDirectory);
            localTerminalService.startOutputForwarding(process, wsSession);

            TerminalSession ts = TerminalSession.builder()
                    .projectId(projectId)
                    .type("LOCAL")
                    .status("ACTIVE")
                    .build();
            ts = sessionRepository.save(ts);

            String sessionId = ts.getId().toString();
            localProcesses.put(sessionId, process);
            return sessionId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create local terminal", e);
        }
    }

    public String createSSHSession(String host, int port, String username, String password,
                                    String privateKey, Long projectId, WebSocketSession wsSession) {
        try {
            Session session = sshTerminalService.createSSHSession(host, port, username, password, privateKey);
            ChannelShell channel = sshTerminalService.openShellChannel(session);
            sshTerminalService.startOutputForwarding(channel, wsSession);

            TerminalSession ts = TerminalSession.builder()
                    .projectId(projectId)
                    .type("SSH")
                    .sshHost(host)
                    .sshPort(port)
                    .sshUsername(username)
                    .status("ACTIVE")
                    .build();
            ts = sessionRepository.save(ts);

            String sessionId = ts.getId().toString();
            sshSessions.put(sessionId, session);
            sshChannels.put(sessionId, channel);
            return sessionId;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create SSH session: " + e.getMessage(), e);
        }
    }

    public void sendInput(String sessionId, String input) {
        try {
            if (localProcesses.containsKey(sessionId)) {
                localTerminalService.sendInput(localProcesses.get(sessionId), input);
            } else if (sshChannels.containsKey(sessionId)) {
                sshTerminalService.sendInput(sshChannels.get(sessionId), input);
            }
        } catch (Exception e) {
            log.error("Failed to send input to session {}", sessionId, e);
        }
    }

    public void closeSession(String sessionId) {
        // Close local process
        Process process = localProcesses.remove(sessionId);
        if (process != null && process.isAlive()) {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly();
        }

        // Close SSH
        ChannelShell channel = sshChannels.remove(sessionId);
        if (channel != null && channel.isConnected()) {
            channel.disconnect();
        }
        Session session = sshSessions.remove(sessionId);
        if (session != null && session.isConnected()) {
            session.disconnect();
        }

        // Update DB
        try {
            Long id = Long.parseLong(sessionId);
            sessionRepository.findById(id).ifPresent(ts -> {
                ts.setStatus("CLOSED");
                ts.setClosedAt(LocalDateTime.now());
                sessionRepository.save(ts);
            });
        } catch (NumberFormatException ignored) {
        }
    }

    public List<TerminalSession> getActiveSessions() {
        return sessionRepository.findByStatus("ACTIVE");
    }

    @Scheduled(fixedRate = 60000)
    public void cleanupIdleSessions() {
        // Clean up sessions where the process has died
        localProcesses.entrySet().removeIf(entry -> {
            if (!entry.getValue().isAlive()) {
                closeSession(entry.getKey());
                return true;
            }
            return false;
        });
    }

    @PreDestroy
    public void shutdown() {
        localProcesses.keySet().forEach(this::closeSession);
        sshSessions.keySet().forEach(this::closeSession);
    }
}
