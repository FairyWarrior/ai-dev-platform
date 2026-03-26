package com.aidevplatform.service.ai;

import com.aidevplatform.dto.request.DiagnosisRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class DiagnosisAiService {

    private final AiChatService aiChatService;
    private final String diagnosisTemplate;

    public DiagnosisAiService(AiChatService aiChatService,
                              @Value("classpath:prompts/diagnosis.st") Resource diagnosisResource) throws IOException {
        this.aiChatService = aiChatService;
        this.diagnosisTemplate = diagnosisResource.getContentAsString(StandardCharsets.UTF_8);
    }

    public Flux<String> analyze(DiagnosisRequest request) {
        String userPrompt = diagnosisTemplate
                .replace("{errorLog}", request.getErrorLog())
                .replace("{language}", request.getLanguage() != null ? request.getLanguage() : "unknown")
                .replace("{sourceCode}", request.getSourceCode() != null ? request.getSourceCode() : "Not provided");

        String conversationId = UUID.randomUUID().toString();
        return aiChatService.stream(conversationId,
                "You are an expert software debugger and problem solver.", userPrompt);
    }

    public Flux<String> suggestFix(DiagnosisRequest request) {
        String prompt = "Based on the following error, provide a concrete code fix:\n\n" +
                "Error: " + request.getErrorLog() + "\n\n" +
                (request.getSourceCode() != null ? "Source code:\n```\n" + request.getSourceCode() + "\n```\n\n" : "") +
                "Provide the corrected code in a markdown code block.";

        String conversationId = UUID.randomUUID().toString();
        return aiChatService.stream(conversationId,
                "You are an expert software debugger. Provide concise, correct fixes.", prompt);
    }
}
