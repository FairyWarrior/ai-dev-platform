package com.aidevplatform.service.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class CommandAiService {

    private final AiChatService aiChatService;
    private final String commandTemplate;

    public CommandAiService(AiChatService aiChatService,
                            @Value("classpath:prompts/command-suggestion.st") Resource commandResource) throws IOException {
        this.aiChatService = aiChatService;
        this.commandTemplate = commandResource.getContentAsString(StandardCharsets.UTF_8);
    }

    public Flux<String> suggestCommand(String description, String workingDirectory) {
        String os = System.getProperty("os.name");
        String shell = os.toLowerCase().contains("win") ? "PowerShell/CMD" : "Bash";

        String userPrompt = commandTemplate
                .replace("{description}", description)
                .replace("{os}", os)
                .replace("{shell}", shell)
                .replace("{workingDirectory}", workingDirectory != null ? workingDirectory : ".");

        String conversationId = UUID.randomUUID().toString();
        return aiChatService.stream(conversationId,
                "You are an expert system administrator.", userPrompt);
    }
}
