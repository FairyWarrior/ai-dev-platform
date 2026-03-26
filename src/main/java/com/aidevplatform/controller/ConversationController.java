package com.aidevplatform.controller;

import com.aidevplatform.entity.Conversation;
import com.aidevplatform.entity.ConversationMessage;
import com.aidevplatform.service.conversation.ConversationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping
    public ResponseEntity<List<Conversation>> list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String module) {
        return ResponseEntity.ok(conversationService.listConversations(projectId, module));
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<List<ConversationMessage>> getMessages(@PathVariable Long id) {
        return ResponseEntity.ok(conversationService.getMessages(id));
    }

    @PostMapping
    public ResponseEntity<Conversation> create(
            @RequestParam(required = false) Long projectId,
            @RequestParam String module,
            @RequestParam(defaultValue = "New Conversation") String title) {
        return ResponseEntity.ok(conversationService.createConversation(projectId, module, title));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        conversationService.deleteConversation(id);
        return ResponseEntity.noContent().build();
    }
}
