package com.aidevplatform.repository;

import com.aidevplatform.entity.TerminalSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TerminalSessionRepository extends JpaRepository<TerminalSession, Long> {
    List<TerminalSession> findByStatus(String status);
}
