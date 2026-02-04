package com.quickserve.service;

import com.quickserve.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class AnalyticsService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProviderRepository providerRepository;
    
    public Map<String, Object> getProviderAnalytics(Integer providerId) {
        Map<String, Object> analytics = new HashMap<>();
        
        Long totalBookings = bookingRepository.countByProviderId(providerId);
        Long completedBookings = bookingRepository.countByProviderIdAndStatus(providerId, "completed");
        Long pendingBookings = bookingRepository.countByProviderIdAndStatus(providerId, "pending");
        
        BigDecimal totalEarnings = paymentRepository.calculateTotalEarnings(providerId);
        Double avgRating = reviewRepository.calculateAverageRating(providerId);
        Long totalReviews = reviewRepository.countByProviderId(providerId);
        
        analytics.put("totalBookings", totalBookings != null ? totalBookings : 0L);
        analytics.put("completedBookings", completedBookings != null ? completedBookings : 0L);
        analytics.put("pendingBookings", pendingBookings != null ? pendingBookings : 0L);
        analytics.put("totalEarnings", totalEarnings != null ? totalEarnings : BigDecimal.ZERO);
        analytics.put("averageRating", avgRating != null ? avgRating : 0.0);
        analytics.put("totalReviews", totalReviews != null ? totalReviews : 0L);
        
        return analytics;
    }
    
    public Map<String, Object> getUserAnalytics(Integer userId) {
        Map<String, Object> analytics = new HashMap<>();
        
        Long totalBookings = bookingRepository.countByUserId(userId);
        Long completedBookings = bookingRepository.countByUserIdAndStatus(userId, "completed");
        Long pendingBookings = bookingRepository.countByUserIdAndStatus(userId, "pending");
        
        BigDecimal totalSpent = paymentRepository.calculateTotalSpent(userId);
        
        analytics.put("totalBookings", totalBookings != null ? totalBookings : 0L);
        analytics.put("completedBookings", completedBookings != null ? completedBookings : 0L);
        analytics.put("pendingBookings", pendingBookings != null ? pendingBookings : 0L);
        analytics.put("totalSpent", totalSpent != null ? totalSpent : BigDecimal.ZERO);
        
        return analytics;
    }
    
    public Map<String, Object> getAdminAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        Long totalUsers = userRepository.count();
        Long totalProviders = providerRepository.count();
        Long totalBookings = bookingRepository.count();
        Long pendingBookings = bookingRepository.countByStatus("pending");
        Long completedBookings = bookingRepository.countByStatus("completed");
        Long totalPayments = paymentRepository.count();
        Long totalReviews = reviewRepository.count();
        
        analytics.put("totalUsers", totalUsers);
        analytics.put("totalProviders", totalProviders);
        analytics.put("totalBookings", totalBookings);
        analytics.put("pendingBookings", pendingBookings != null ? pendingBookings : 0L);
        analytics.put("completedBookings", completedBookings != null ? completedBookings : 0L);
        analytics.put("totalPayments", totalPayments);
        analytics.put("totalReviews", totalReviews);
        
        return analytics;
    }
}

