package com.aidevplatform.service.conversation;

import com.aidevplatform.entity.Conversation;
import com.aidevplatform.entity.ConversationMessage;
import com.aidevplatform.repository.ConversationMessageRepository;
import com.aidevplatform.repository.ConversationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationMessageRepository messageRepository;

    public ConversationService(ConversationRepository conversationRepository,
                               ConversationMessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    public List<Conversation> listConversations(Long projectId, String module) {
        if (projectId != null) {
            return conversationRepository.findByProjectIdOrderByUpdatedAtDesc(projectId);
        }
        if (module != null) {
            return conversationRepository.findByModuleOrderByUpdatedAtDesc(module);
        }
        return conversationRepository.findAllByOrderByUpdatedAtDesc();
    }

    public Conversation createConversation(Long projectId, String module, String title) {
        Conversation conversation = Conversation.builder()
                .projectId(projectId)
                .module(module)
                .title(title)
                .build();
        return conversationRepository.save(conversation);
    }

    public List<ConversationMessage> getMessages(Long conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    public ConversationMessage addMessage(Long conversationId, String role, String content) {
        // Update conversation's updatedAt
        conversationRepository.findById(conversationId).ifPresent(c -> {
            conversationRepository.save(c);
        });

        ConversationMessage message = ConversationMessage.builder()
                .conversationId(conversationId)
                .role(role)
                .content(content)
                .build();
        return messageRepository.save(message);
    }

    public void deleteConversation(Long id) {
        conversationRepository.deleteById(id);
    }
}
