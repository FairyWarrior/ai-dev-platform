package com.aidevplatform.dto.request;

import lombok.Data;

@Data
public class TerminalCommandRequest {
    private String description;
    private String sessionId;
}
