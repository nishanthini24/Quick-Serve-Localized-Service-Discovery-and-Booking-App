package com.quickserve.controller;

import com.quickserve.entity.ChatMessage;
import com.quickserve.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody ChatMessage message) {
        try {
            ChatMessage saved = chatService.sendMessage(message);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/conversation")
    public ResponseEntity<List<ChatMessage>> getConversation(
            @RequestParam Integer userId1,
            @RequestParam Integer userId2) {
        return ResponseEntity.ok(chatService.getConversation(userId1, userId2));
    }
    
    @GetMapping("/unread/{receiverId}")
    public ResponseEntity<List<ChatMessage>> getUnreadMessages(@PathVariable Integer receiverId) {
        return ResponseEntity.ok(chatService.getUnreadMessages(receiverId));
    }
    
    @GetMapping("/unread-count/{receiverId}")
    public ResponseEntity<Map<String, Object>> getUnreadCount(@PathVariable Integer receiverId) {
        Long count = chatService.getUnreadCount(receiverId);
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    @PutMapping("/{messageId}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Integer messageId) {
        Map<String, Object> response = new HashMap<>();
        try {
            chatService.markAsRead(messageId);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    // WebSocket endpoint
    @MessageMapping("/chat.send")
    @SendTo("/topic/messages")
    public ChatMessage sendMessageViaWebSocket(ChatMessage message) {
        return chatService.sendMessage(message);
    }
}

