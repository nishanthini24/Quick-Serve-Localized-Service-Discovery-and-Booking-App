package com.quickserve.service;

import com.quickserve.entity.ChatMessage;
import com.quickserve.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    public ChatMessage sendMessage(ChatMessage message) {
        message.setCreatedAt(LocalDateTime.now());
        message.setIsRead(false);
        return chatMessageRepository.save(message);
    }
    
    public List<ChatMessage> getConversation(Integer userId1, Integer userId2) {
        return chatMessageRepository.findConversation(userId1, userId2);
    }
    
    public List<ChatMessage> getUnreadMessages(Integer receiverId) {
        return chatMessageRepository.findUnreadMessages(receiverId);
    }
    
    public Long getUnreadCount(Integer receiverId) {
        return chatMessageRepository.countByReceiverIdAndIsReadFalse(receiverId);
    }
    
    public void markAsRead(Integer messageId) {
        chatMessageRepository.findById(messageId).ifPresent(message -> {
            message.setIsRead(true);
            chatMessageRepository.save(message);
        });
    }
    
    public void markConversationAsRead(Integer senderId, Integer receiverId) {
        List<ChatMessage> messages = chatMessageRepository.findConversation(senderId, receiverId);
        messages.stream()
            .filter(m -> m.getReceiverId().equals(receiverId) && !m.getIsRead())
            .forEach(m -> {
                m.setIsRead(true);
                chatMessageRepository.save(m);
            });
    }
}

