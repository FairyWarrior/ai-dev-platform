package com.aidevplatform.config;

import com.aidevplatform.websocket.ExecutionWebSocketHandler;
import com.aidevplatform.websocket.TerminalWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final TerminalWebSocketHandler terminalWebSocketHandler;
    private final ExecutionWebSocketHandler executionWebSocketHandler;

    public WebSocketConfig(TerminalWebSocketHandler terminalWebSocketHandler,
                           ExecutionWebSocketHandler executionWebSocketHandler) {
        this.terminalWebSocketHandler = terminalWebSocketHandler;
        this.executionWebSocketHandler = executionWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(terminalWebSocketHandler, "/ws/terminal/{sessionId}")
                .setAllowedOrigins("*");
        registry.addHandler(executionWebSocketHandler, "/ws/execution/{executionId}")
                .setAllowedOrigins("*");
    }
}
