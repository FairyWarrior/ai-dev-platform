package com.aidevplatform.service.ai;

import com.aidevplatform.dto.request.TestGenRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class TestGenAiService {

    private final AiChatService aiChatService;
    private final String testGenTemplate;

    public TestGenAiService(AiChatService aiChatService,
                            @Value("classpath:prompts/test-generation.st") Resource testGenResource) throws IOException {
        this.aiChatService = aiChatService;
        this.testGenTemplate = testGenResource.getContentAsString(StandardCharsets.UTF_8);
    }

    public Flux<String> generateTests(TestGenRequest request) {
        String framework = resolveFramework(request.getLanguage(), request.getFramework());

        String userPrompt = testGenTemplate
                .replace("{language}", request.getLanguage())
                .replace("{framework}", framework)
                .replace("{sourceCode}", request.getSourceCode());

        String conversationId = UUID.randomUUID().toString();
        return aiChatService.stream(conversationId,
                "You are an expert test engineer specializing in " + framework + ".", userPrompt);
    }

    private String resolveFramework(String language, String framework) {
        if (framework != null && !framework.isBlank()) {
            return framework;
        }
        return switch (language.toLowerCase()) {
            case "java" -> "JUnit 5";
            case "python" -> "pytest";
            case "javascript", "typescript" -> "Jest";
            default -> "appropriate testing framework";
        };
    }
}
