package com.aidevplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TestGenRequest {
    @NotBlank(message = "Source code is required")
    private String sourceCode;
    private String language = "java";
    private Long projectId;
    private String framework;
}
