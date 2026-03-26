package com.aidevplatform.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "terminal_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TerminalSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id")
    private Long projectId;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(name = "ssh_host")
    private String sshHost;

    @Column(name = "ssh_port")
    @Builder.Default
    private Integer sshPort = 22;

    @Column(name = "ssh_username", length = 100)
    private String sshUsername;

    @Column(length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
