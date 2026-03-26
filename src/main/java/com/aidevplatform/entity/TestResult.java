package com.aidevplatform.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_file_id", nullable = false)
    private Long codeFileId;

    @Lob
    @Column(name = "test_code", nullable = false, columnDefinition = "CLOB")
    private String testCode;

    @Column(length = 50)
    private String framework;

    @Builder.Default
    private Integer passed = 0;

    @Builder.Default
    private Integer failed = 0;

    @Builder.Default
    private Integer total = 0;

    @Builder.Default
    @Column(name = "coverage_percent")
    private Double coveragePercent = 0.0;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String output;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @PrePersist
    protected void onCreate() {
        executedAt = LocalDateTime.now();
    }
}
