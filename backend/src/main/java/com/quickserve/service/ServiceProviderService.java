package com.quickserve.service;

import com.quickserve.entity.ServiceProvider;
import com.quickserve.repository.ProviderRepository;
import com.quickserve.repository.BookingRepository;
import com.quickserve.repository.ReviewRepository;
import com.quickserve.repository.UserRepository;
import com.quickserve.repository.ComplaintRepository;
import com.quickserve.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ServiceProviderService {
    
    @Autowired
    private ProviderRepository providerRepository;
     @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ComplaintRepository complaintRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // ========================================
    // REGISTER PROVIDER - WITH APPROVAL PENDING
    // ========================================
    public ServiceProvider registerProvider(ServiceProvider provider) {
        // Check if email already exists
        if (providerRepository.existsByEmail(provider.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        
        // Encrypt password
        provider.setPassword(passwordEncoder.encode(provider.getPassword()));
        
        // Set default values
        provider.setCreatedAt(LocalDateTime.now());
        provider.setRating(BigDecimal.ZERO);
        provider.setTotalReviews(0);
        
        // ✅ SET APPROVAL STATUS TO FALSE (PENDING)
        provider.setIsApproved(false);
        provider.setApprovalDate(null);
        
        return providerRepository.save(provider);
    }
    
    // ========================================
    // LOGIN PROVIDER - CHECK APPROVAL STATUS
    // ========================================
    public ServiceProvider loginProvider(String email, String password) {
        ServiceProvider provider = providerRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Provider not found"));
        
        // Verify password with encrypted password
        if (!passwordEncoder.matches(password, provider.getPassword())) {
            throw new RuntimeException("Invalid password");
        }
        
        // ✅ CHECK IF PROVIDER IS APPROVED
        if (provider.getIsApproved() == null || !provider.getIsApproved()) {
            throw new RuntimeException("Your account is pending admin approval. Please wait for confirmation.");
        }
        
        return provider;
    }
    
    // ========================================
    // GET PROVIDER BY ID
    // ========================================
    public ServiceProvider getProviderById(Integer providerId) {
        return providerRepository.findById(providerId)
            .orElseThrow(() -> new RuntimeException("Provider not found"));
    }
    
    // ========================================
    // UPDATE PROVIDER
    // ========================================
    public ServiceProvider updateProvider(Integer providerId, ServiceProvider providerData) {
        ServiceProvider provider = getProviderById(providerId);
        
        // Update basic fields
        if (providerData.getName() != null) {
            provider.setName(providerData.getName());
        }
        if (providerData.getPhone() != null) {
            provider.setPhone(providerData.getPhone());
        }
        if (providerData.getServiceType() != null) {
            provider.setServiceType(providerData.getServiceType());
        }
        if (providerData.getExperience() != null) {
            provider.setExperience(providerData.getExperience());
        }
        if (providerData.getServiceCost() != null) {
            provider.setServiceCost(providerData.getServiceCost());
        }
        if (providerData.getLocation() != null) {
            provider.setLocation(providerData.getLocation());
        }
        if (providerData.getAvailability() != null) {
            provider.setAvailability(providerData.getAvailability());
        }
        if (providerData.getProfileImageUrl() != null) {
            provider.setProfileImageUrl(providerData.getProfileImageUrl());
        }
        if (providerData.getBio() != null) {
            provider.setBio(providerData.getBio());
        }
        
        // ✅ UPDATE APPROVAL STATUS (ADMIN ONLY)
        if (providerData.getIsApproved() != null) {
            provider.setIsApproved(providerData.getIsApproved());
        }
        if (providerData.getApprovalDate() != null) {
            provider.setApprovalDate(providerData.getApprovalDate());
        }
        
        provider.setUpdatedAt(LocalDateTime.now());
        return providerRepository.save(provider);
    }
    
    // ========================================
    // APPROVE PROVIDER (ADMIN FUNCTION)
    // ========================================
    public ServiceProvider approveProvider(Integer providerId) {
        ServiceProvider provider = getProviderById(providerId);
        
        provider.setIsApproved(true);
        provider.setApprovalDate(LocalDateTime.now());
        provider.setUpdatedAt(LocalDateTime.now());
        
        return providerRepository.save(provider);
    }
    
    // ========================================
    // REJECT/REVOKE PROVIDER (ADMIN FUNCTION)
    // ========================================
    public ServiceProvider rejectProvider(Integer providerId) {
        ServiceProvider provider = getProviderById(providerId);
        
        provider.setIsApproved(false);
        provider.setApprovalDate(null);
        provider.setUpdatedAt(LocalDateTime.now());
        
        return providerRepository.save(provider);
    }
    
    // ========================================
    // GET ALL PROVIDERS
    // ========================================
    public List<ServiceProvider> getAllProviders() {
        return providerRepository.findAll();
    }
    
    // ========================================
    // GET APPROVED PROVIDERS ONLY
    // ========================================
    public List<ServiceProvider> getApprovedProviders() {
        return providerRepository.findAll().stream()
            .filter(p -> p.getIsApproved() != null && p.getIsApproved())
            .toList();
    }
    
    // ========================================
    // GET PENDING PROVIDERS (ADMIN)
    // ========================================
    public List<ServiceProvider> getPendingProviders() {
        return providerRepository.findAll().stream()
            .filter(p -> p.getIsApproved() == null || !p.getIsApproved())
            .toList();
    }
    
    // ========================================
    // GET PROVIDERS BY SERVICE TYPE
    // ========================================
    public List<ServiceProvider> getProvidersByServiceType(String serviceType) {
        return providerRepository.findByServiceType(serviceType).stream()
            .filter(p -> p.getIsApproved() != null && p.getIsApproved())
            .toList();
    }
    
    // ========================================
    // GET PROVIDERS BY LOCATION
    // ========================================
    public List<ServiceProvider> getProvidersByLocation(String location) {
        return providerRepository.findByLocation(location).stream()
            .filter(p -> p.getIsApproved() != null && p.getIsApproved())
            .toList();
    }
    
    // ========================================
    // SEARCH PROVIDERS (APPROVED ONLY)
    // ========================================
    public List<ServiceProvider> searchProviders(String serviceType, String location) {
        List<ServiceProvider> providers;
        
        if (location != null && !location.isEmpty()) {
            providers = providerRepository.findByServiceTypeAndLocation(serviceType, location);
        } else {
            providers = providerRepository.findByServiceType(serviceType);
        }
        
        // ✅ FILTER ONLY APPROVED PROVIDERS
        return providers.stream()
            .filter(p -> p.getIsApproved() != null && p.getIsApproved())
            .toList();
    }
    
    // ========================================
    // DELETE PROVIDER
    // ========================================
    public void deleteProvider(Integer providerId) {
        if (!providerRepository.existsById(providerId)) {
            throw new RuntimeException("Provider not found");
        }
        providerRepository.deleteById(providerId);
    }
    
    // ========================================
    // UPDATE PROVIDER RATING (AFTER REVIEW)
    // ========================================
    public ServiceProvider updateProviderRating(Integer providerId, BigDecimal newRating, Integer totalReviews) {
        ServiceProvider provider = getProviderById(providerId);
        
        provider.setRating(newRating);
        provider.setTotalReviews(totalReviews);
        provider.setUpdatedAt(LocalDateTime.now());
        
        return providerRepository.save(provider);
    }
    @Transactional
public void deleteUser(Integer userId) {

    // 1) Delete user reviews
    reviewRepository.deleteByUserId(userId);

    // 2) Delete user complaints
    complaintRepository.deleteByUserId(userId);

    // 3) Delete bookings made by the user
    bookingRepository.deleteByUserId(userId);

    // 4) Delete payments made by user (optional if needed)
    

    // 5) Delete user account
    userRepository.deleteById(userId);
}

}
