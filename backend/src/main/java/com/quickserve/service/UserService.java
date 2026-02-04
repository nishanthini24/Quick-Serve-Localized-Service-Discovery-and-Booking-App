package com.quickserve.service;

import com.quickserve.entity.User;
import com.quickserve.repository.UserRepository;
import com.quickserve.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private ComplaintRepository complaintRepository;
  @Autowired
    private ReviewRepository reviewRepository;
    
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        user.setCreatedAt(LocalDateTime.now());
        // user.setIsEmailVerified(false);
        return userRepository.save(user);
    }
    
    public User loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }
        
        return user;
    }
    
    public User getUserById(Integer userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    public User updateUser(Integer userId, User userData) {
        User user = getUserById(userId);
        
        if (userData.getName() != null) user.setName(userData.getName());
        if (userData.getPhone() != null) user.setPhone(userData.getPhone());
        if (userData.getAddress() != null) user.setAddress(userData.getAddress());
        if (userData.getProfileImageUrl() != null) user.setProfileImageUrl(userData.getProfileImageUrl());
        
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    // public void deleteUser(Integer userId) {
    //     userRepository.deleteById(userId);
    // }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    // ========================================
// MARK EMAIL AS VERIFIED
// ========================================
// ========================================
// MARK EMAIL AS VERIFIED
// ========================================
public User markEmailAsVerified(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found"));
    
    //user.setIsEmailVerified(true);
    user.setUpdatedAt(LocalDateTime.now());
    
    return userRepository.save(user);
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

