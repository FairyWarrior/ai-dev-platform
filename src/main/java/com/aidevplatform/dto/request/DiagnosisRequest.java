package com.aidevplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiagnosisRequest {
    @NotBlank(message = "Error log is required")
    private String errorLog;
    private String sourceCode;
    private String language;
    private Long projectId;
    private String filePath;
}
