package com.quickserve.controller;

import com.quickserve.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.quickserve.entity.User;              // User entity class
import com.quickserve.repository.UserRepository; // UserRepository interface
import java.time.LocalDateTime;                  // For OTP expiry check
import java.util.Optional;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailController {
    
    @Autowired
    private EmailService emailService;
    @Autowired
    private UserRepository userRepository;
    /**
     * Send OTP for email verification
     * POST /api/email/send-otp
     */
    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, Object>> sendOTP(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String email = request.get("email");
            String name = request.get("name");
            
            // Validate email format
            if (!emailService.isValidEmail(email)) {
                response.put("success", false);
                response.put("message", "Invalid email format");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Send OTP
            emailService.sendOTP(email, name);
            
            response.put("success", true);
            response.put("message", "OTP sent to " + email);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send OTP: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Verify OTP
     * POST /api/email/verify-otp
     */
   
   @PostMapping("/verify-otp")
public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody Map<String, String> request) {
    Map<String, Object> response = new HashMap<>();
    try {
        String email = request.get("email");
        String otp = request.get("otp");
        
        System.out.println("📧 Verifying OTP for email: " + email);
        System.out.println("🔢 Received OTP: " + otp);
        
        if (email == null || email.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (otp == null || otp.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "OTP is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Normalize email to lowercase
        email = email.toLowerCase().trim();
        otp = otp.trim();
        
        // Find user by email - handle Optional
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (!userOptional.isPresent()) {
            System.err.println("❌ User not found for email: " + email);
            response.put("success", false);
            response.put("message", "User not found. Please register first.");
            return ResponseEntity.status(404).body(response);
        }
        
        User user = userOptional.get();
        
        System.out.println("✅ User found: " + user.getName());
        System.out.println("📝 Stored OTP: " + user.getOtp());
        System.out.println("⏰ OTP Expiry: " + user.getOtpExpiry());
        
        // Check if OTP matches
        if (!otp.equals(user.getOtp())) {
            System.err.println("❌ OTP mismatch");
            response.put("success", false);
            response.put("message", "Invalid OTP. Please check and try again.");
            return ResponseEntity.ok(response);
        }
        
        // Check if OTP expired
        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            System.err.println("❌ OTP expired");
            response.put("success", false);
            response.put("message", "OTP has expired. Please request a new one.");
            return ResponseEntity.ok(response);
        }
        
        // Mark user as verified
        user.setEmailVerified(true);
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);
        
        System.out.println("✅ Email verified successfully for: " + email);
        
        response.put("success", true);
        response.put("message", "Email verified successfully!");
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.err.println("❌ Verification error: " + e.getMessage());
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Verification failed: " + e.getMessage());
        return ResponseEntity.status(500).body(response);
    }
}


    
    /**
     * Validate email format
     * GET /api/email/validate?email=test@example.com
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();
        
        boolean isValid = emailService.isValidEmail(email);
        
        response.put("valid", isValid);
        response.put("email", email);
        
        return ResponseEntity.ok(response);
    }
}
