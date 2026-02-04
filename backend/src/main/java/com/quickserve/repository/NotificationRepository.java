package com.quickserve.repository;

import com.quickserve.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(Integer userId);
    List<Notification> findByProviderIdOrderByCreatedAtDesc(Integer providerId);
    List<Notification> findByAdminIdOrderByCreatedAtDesc(Integer adminId);
    
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Integer userId);
    List<Notification> findByProviderIdAndIsReadFalseOrderByCreatedAtDesc(Integer providerId);
    
    Long countByUserIdAndIsReadFalse(Integer userId);
    Long countByProviderIdAndIsReadFalse(Integer providerId);
    Long countByAdminIdAndIsReadFalse(Integer adminId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.userId = :userId")
    void markAllAsReadForUser(@Param("userId") Integer userId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.providerId = :providerId")
    void markAllAsReadForProvider(@Param("providerId") Integer providerId);
}
