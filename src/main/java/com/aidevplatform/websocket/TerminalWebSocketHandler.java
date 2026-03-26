package com.aidevplatform.websocket;

import com.aidevplatform.service.terminal.TerminalSessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TerminalWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(TerminalWebSocketHandler.class);

    private final TerminalSessionManager sessionManager;
    private final Map<String, String> wsToTerminalSession = new ConcurrentHashMap<>();

    public TerminalWebSocketHandler(TerminalSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String sessionId = extractSessionId(session);
        if (sessionId != null) {
            wsToTerminalSession.put(session.getId(), sessionId);
            log.info("Terminal WebSocket connected: ws={}, terminal={}", session.getId(), sessionId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String terminalSessionId = wsToTerminalSession.get(session.getId());
        if (terminalSessionId != null) {
            sessionManager.sendInput(terminalSessionId, message.getPayload());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String terminalSessionId = wsToTerminalSession.remove(session.getId());
        if (terminalSessionId != null) {
            log.info("Terminal WebSocket disconnected: ws={}, terminal={}", session.getId(), terminalSessionId);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Terminal WebSocket error: {}", session.getId(), exception);
    }

    private String extractSessionId(WebSocketSession session) {
        String path = session.getUri() != null ? session.getUri().getPath() : "";
        String[] parts = path.split("/");
        return parts.length > 0 ? parts[parts.length - 1] : null;
    }
}
