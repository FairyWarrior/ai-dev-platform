package com.aidevplatform.dto.request;

import lombok.Data;

@Data
public class ExecutionRequest {
    private Long projectId;
    private String command;
    private String language;
    private String entryPoint;
}
