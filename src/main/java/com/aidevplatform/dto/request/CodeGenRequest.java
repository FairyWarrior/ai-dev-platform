package com.aidevplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodeGenRequest {
    @NotBlank(message = "Prompt is required")
    private String prompt;
    private String language = "java";
    private Long projectId;
    private Long conversationId;
    private String documentText;
}
