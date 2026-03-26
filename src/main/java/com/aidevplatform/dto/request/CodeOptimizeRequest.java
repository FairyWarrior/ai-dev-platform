package com.aidevplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodeOptimizeRequest {
    @NotBlank(message = "Code is required")
    private String code;
    private String language = "java";
    private String optimizationGoal = "performance and readability";
    private Long projectId;
    private Long conversationId;
}
