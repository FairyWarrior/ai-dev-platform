package com.aidevplatform.service.ai;

import com.aidevplatform.dto.request.CodeGenRequest;
import com.aidevplatform.dto.request.CodeOptimizeRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class CodeGenAiService {

    private final AiChatService aiChatService;
    private final String codeGenTemplate;
    private final String codeOptTemplate;

    public CodeGenAiService(AiChatService aiChatService,
                            @Value("classpath:prompts/code-generation.st") Resource codeGenResource,
                            @Value("classpath:prompts/code-optimization.st") Resource codeOptResource) throws IOException {
        this.aiChatService = aiChatService;
        this.codeGenTemplate = codeGenResource.getContentAsString(StandardCharsets.UTF_8);
        this.codeOptTemplate = codeOptResource.getContentAsString(StandardCharsets.UTF_8);
    }

    public Flux<String> generateCode(CodeGenRequest request) {
        String conversationId = request.getConversationId() != null
                ? request.getConversationId().toString()
                : UUID.randomUUID().toString();

        String systemPrompt = codeGenTemplate
                .replace("{language}", request.getLanguage())
                .replace("{documentContext}", request.getDocumentText() != null ? request.getDocumentText() : "N/A");

        return aiChatService.stream(conversationId, systemPrompt, request.getPrompt());
    }

    public Flux<String> optimizeCode(CodeOptimizeRequest request) {
        String conversationId = request.getConversationId() != null
                ? request.getConversationId().toString()
                : UUID.randomUUID().toString();

        String userPrompt = codeOptTemplate
                .replace("{language}", request.getLanguage())
                .replace("{code}", request.getCode())
                .replace("{optimizationGoal}", request.getOptimizationGoal());

        return aiChatService.stream(conversationId,
                "You are an expert code reviewer and optimizer.", userPrompt);
    }
}
