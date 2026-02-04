package com.quickserve.service;

import com.quickserve.entity.Notification;
import com.quickserve.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    public Notification sendNotificationToUser(Integer userId, String message) {
        System.out.println("📤 Sending notification to user " + userId);
        
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setProviderId(null);
        notification.setAdminId(null);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        
        Notification saved = notificationRepository.save(notification);
        System.out.println("✅ Notification saved: ID " + saved.getNotificationId());
        
        return saved;
    }
    
    public Notification sendNotificationToProvider(Integer providerId, String message) {
        System.out.println("📤 Sending notification to provider " + providerId);
        
        Notification notification = new Notification();
        notification.setUserId(null);
        notification.setProviderId(providerId);
        notification.setAdminId(null);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        
        Notification saved = notificationRepository.save(notification);
        System.out.println("✅ Notification saved: ID " + saved.getNotificationId());
        
        return saved;
    }
    
    public Notification sendNotificationToAdmin(Integer adminId, String message) {
        Notification notification = new Notification();
        notification.setUserId(null);
        notification.setProviderId(null);
        notification.setAdminId(adminId);
        notification.setMessage(message);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        
        return notificationRepository.save(notification);
    }
    
    public void sendBookingStatusNotification(Integer userId, Integer bookingId, String status, String serviceType) {
        try {
            String message = "";
            
            switch (status.toLowerCase()) {
                case "confirmed":
                    message = "✅ Your booking #" + bookingId + " for " + serviceType + " has been confirmed!";
                    break;
                case "cancelled":
                    message = "❌ Your booking #" + bookingId + " for " + serviceType + " has been cancelled.";
                    break;
                case "completed":
                    message = "✨ Your booking #" + bookingId + " for " + serviceType + " is completed! Please leave a review.";
                    break;
                case "pending":
                    message = "⏳ Your booking #" + bookingId + " for " + serviceType + " is pending.";
                    break;
                default:
                    message = "📋 Booking #" + bookingId + " status: " + status;
            }
            
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setProviderId(null);
            notification.setAdminId(null);
            notification.setBookingId(bookingId);
            notification.setMessage(message);
            notification.setIsRead(false);
            notification.setCreatedAt(LocalDateTime.now());
            
            notificationRepository.save(notification);
            System.out.println("✅ Booking status notification sent");
            
        } catch (Exception e) {
            System.err.println("❌ Error creating notification: " + e.getMessage());
        }
    }
    
    public List<Notification> getUserNotifications(Integer userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<Notification> getProviderNotifications(Integer providerId) {
        return notificationRepository.findByProviderIdOrderByCreatedAtDesc(providerId);
    }
    
    public List<Notification> getAdminNotifications(Integer adminId) {
        return notificationRepository.findByAdminIdOrderByCreatedAtDesc(adminId);
    }
    
    public Long getUnreadCountForUser(Integer userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    public Long getUnreadCountForProvider(Integer providerId) {
        return notificationRepository.countByProviderIdAndIsReadFalse(providerId);
    }
    
    public void markAsRead(Integer notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        });
    }
    
    public void markAllAsReadForUser(Integer userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }
    
    public void markAllAsReadForProvider(Integer providerId) {
        notificationRepository.markAllAsReadForProvider(providerId);
    }
    
    public void deleteNotification(Integer notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}
