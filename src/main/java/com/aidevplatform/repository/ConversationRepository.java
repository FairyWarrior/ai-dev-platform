package com.aidevplatform.repository;

import com.aidevplatform.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    List<Conversation> findByProjectIdOrderByUpdatedAtDesc(Long projectId);
    List<Conversation> findByModuleOrderByUpdatedAtDesc(String module);
    List<Conversation> findAllByOrderByUpdatedAtDesc();
}
