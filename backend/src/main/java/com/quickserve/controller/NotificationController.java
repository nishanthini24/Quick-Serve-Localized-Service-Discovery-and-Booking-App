package com.quickserve.controller;

import com.quickserve.entity.Notification;
import com.quickserve.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Integer userId) {
        System.out.println("🔔 GET /api/notifications/user/" + userId);
        List<Notification> notifications = notificationService.getUserNotifications(userId);
        System.out.println("✅ Returning " + notifications.size() + " notifications");
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Notification>> getProviderNotifications(@PathVariable Integer providerId) {
        System.out.println("🔔 GET /api/notifications/provider/" + providerId);
        List<Notification> notifications = notificationService.getProviderNotifications(providerId);
        System.out.println("✅ Returning " + notifications.size() + " notifications");
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/admin/{adminId}")
    public ResponseEntity<List<Notification>> getAdminNotifications(@PathVariable Integer adminId) {
        return ResponseEntity.ok(notificationService.getAdminNotifications(adminId));
    }
    
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Object>> getUserUnreadCount(@PathVariable Integer userId) {
        Long count = notificationService.getUnreadCountForUser(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    @GetMapping("/provider/{providerId}/unread-count")
    public ResponseEntity<Map<String, Object>> getProviderUnreadCount(@PathVariable Integer providerId) {
        Long count = notificationService.getUnreadCountForProvider(providerId);
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Integer notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.markAsRead(notificationId);
            response.put("success", true);
            response.put("message", "Marked as read");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PutMapping("/user/{userId}/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllAsReadForUser(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.markAllAsReadForUser(userId);
            response.put("success", true);
            response.put("message", "All marked as read");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PutMapping("/provider/{providerId}/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllAsReadForProvider(@PathVariable Integer providerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.markAllAsReadForProvider(providerId);
            response.put("success", true);
            response.put("message", "All marked as read");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> deleteNotification(@PathVariable Integer notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            notificationService.deleteNotification(notificationId);
            response.put("success", true);
            response.put("message", "Notification deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

