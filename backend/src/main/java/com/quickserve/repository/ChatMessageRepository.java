package com.quickserve.repository;

import com.quickserve.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {
    
    @Query("SELECT m FROM ChatMessage m WHERE (m.senderId = :id1 AND m.receiverId = :id2) OR (m.senderId = :id2 AND m.receiverId = :id1) ORDER BY m.createdAt ASC")
    List<ChatMessage> findConversation(@Param("id1") Integer id1, @Param("id2") Integer id2);
    
    @Query("SELECT m FROM ChatMessage m WHERE m.receiverId = :receiverId AND m.isRead = false")
    List<ChatMessage> findUnreadMessages(@Param("receiverId") Integer receiverId);
    
    Long countByReceiverIdAndIsReadFalse(Integer receiverId);
}

