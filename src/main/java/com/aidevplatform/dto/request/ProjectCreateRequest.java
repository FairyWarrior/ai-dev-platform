package com.aidevplatform.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectCreateRequest {
    @NotBlank(message = "Project name is required")
    private String name;
    private String description;
    private String language;
}
