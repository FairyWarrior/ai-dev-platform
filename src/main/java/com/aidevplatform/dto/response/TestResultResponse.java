package com.aidevplatform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResultResponse {
    private Long id;
    private String testCode;
    private String framework;
    private Integer passed;
    private Integer failed;
    private Integer total;
    private Double coveragePercent;
    private String output;
    private LocalDateTime executedAt;
}
