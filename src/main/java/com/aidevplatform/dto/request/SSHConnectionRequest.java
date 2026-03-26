package com.aidevplatform.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SSHConnectionRequest {
    @NotBlank(message = "Host is required")
    private String host;
    private int port = 22;
    @NotBlank(message = "Username is required")
    private String username;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String privateKey;
    private Long projectId;
}
