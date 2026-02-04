package com.quickserve.controller;

import com.quickserve.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    
    @Autowired
    private AnalyticsService analyticsService;
    
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<Map<String, Object>> getProviderAnalytics(@PathVariable Integer providerId) {
        System.out.println("📊 GET /api/analytics/provider/" + providerId);
        Map<String, Object> analytics = analyticsService.getProviderAnalytics(providerId);
        return ResponseEntity.ok(analytics);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserAnalytics(@PathVariable Integer userId) {
        System.out.println("📊 GET /api/analytics/user/" + userId);
        Map<String, Object> analytics = analyticsService.getUserAnalytics(userId);
        return ResponseEntity.ok(analytics);
    }
    
    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminAnalytics() {
        System.out.println("📊 GET /api/analytics/admin");
        Map<String, Object> analytics = analyticsService.getAdminAnalytics();
        return ResponseEntity.ok(analytics);
    }
}

