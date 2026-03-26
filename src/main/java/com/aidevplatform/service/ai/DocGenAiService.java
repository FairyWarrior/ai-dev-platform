package com.aidevplatform.service.ai;

import com.aidevplatform.dto.request.DocGenRequest;
import com.aidevplatform.service.project.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class DocGenAiService {

    private final AiChatService aiChatService;
    private final FileService fileService;
    private final String docGenTemplate;

    public DocGenAiService(AiChatService aiChatService,
                           FileService fileService,
                           @Value("classpath:prompts/doc-generation.st") Resource docGenResource) throws IOException {
        this.aiChatService = aiChatService;
        this.fileService = fileService;
        this.docGenTemplate = docGenResource.getContentAsString(StandardCharsets.UTF_8);
    }

    public Flux<String> generateDocument(DocGenRequest request) {
        String fileStructure = fileService.getFileTreeAsText(request.getProjectId());
        String codeSamples = fileService.getCodeSamples(request.getProjectId(), request.getFilePaths());

        String userPrompt = docGenTemplate
                .replace("{fileStructure}", fileStructure)
                .replace("{codeSamples}", codeSamples)
                .replace("{docType}", request.getDocType());

        String conversationId = UUID.randomUUID().toString();
        return aiChatService.stream(conversationId,
                "You are an expert technical writer and software architect.", userPrompt);
    }
}
