package com.quickserve.controller;

import com.quickserve.entity.User;
import com.quickserve.service.EmailService;
import com.quickserve.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.quickserve.repository.UserRepository;
import java.util.Optional;
import java.util.Random;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    private final UserService userService;
    
    @Autowired
    private EmailService emailService;
      @Autowired
    private UserRepository userRepository;
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    // ========================================
    // REGISTER - UPDATED
    // ========================================
 
    
    // ========================================
    // LOGIN - UPDATED WITH EMAIL VERIFICATION CHECK
    // ========================================
   @PostMapping("/login")
public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> request) {
    Map<String, Object> response = new HashMap<>();
    try {
        String email = request.get("email").toLowerCase().trim();
        String password = request.get("password");
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (!userOpt.isPresent()) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(401).body(response);
        }
        
        User user = userOpt.get();
        
        // Debug log
        System.out.println("📧 User found: " + user.getEmail());
        System.out.println("✅ Email verified: " + user.getEmailVerified());
        
        // Check email verification
        if (user.getEmailVerified() == null || !user.getEmailVerified()) {
            System.err.println("❌ Email not verified for: " + email);
            response.put("success", false);
            response.put("message", "Please verify your email before logging in");
            response.put("requiresVerification", true);
            response.put("email", email);
            return ResponseEntity.status(403).body(response);
        }
        
        // Password check
        if (!password.equals(user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(401).body(response);
        }
        
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", user);
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Login failed");
        return ResponseEntity.status(500).body(response);
    }
}

    // ========================================
    // SEND OTP - UPDATED
    // ========================================
@PostMapping("/send-otp")
public ResponseEntity<Map<String, Object>> sendOTP(@RequestBody Map<String, String> request) {
    Map<String, Object> response = new HashMap<>();
    try {
        String email = request.get("email");
        
        if (email == null || email.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        email = email.toLowerCase().trim();
        
        System.out.println("📧 OTP request for: " + email);
    
            
         
            
        Optional<User> existingUser = userRepository.findByEmail(email);
        
        String otp = String.format("%06d", new Random().nextInt(999999));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);
        
        System.out.println("🔢 OTP: " + otp + " (Expires in 5 minutes)");
        
        User tempUser;
        if (existingUser.isPresent()) {
            tempUser = existingUser.get();
            
            if (tempUser.getEmailVerified() != null && tempUser.getEmailVerified()) {
                 emailService.sendOTPEmail(email, otp);
            
            System.out.println("✅ OTP stored and email sent for: " + email);
            
                response.put("success", false);
                response.put("message", "Email already registered");
                return ResponseEntity.badRequest().body(response);
            }
        } else {
            tempUser = new User();
            tempUser.setEmail(email);
            tempUser.setName("TEMP_" + System.currentTimeMillis());
            tempUser.setPassword("TEMP_PASSWORD"); // ⭐ Temporary password
            tempUser.setEmailVerified(false);
            tempUser.setCreatedAt(LocalDateTime.now());
        }
        
        tempUser.setOtp(otp);
        tempUser.setOtpExpiry(expiry);
        userRepository.save(tempUser);
        
        System.out.println("✅ OTP stored for: " + email);
        emailService.sendOTPEmail(email, otp);

        response.put("success", true);
        response.put("message", "OTP sent to email");
        response.put("otp", otp); // ⚠️ Remove in production
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.err.println("❌ Error: " + e.getMessage());
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Failed to send OTP");
        return ResponseEntity.status(500).body(response);
    }
}



@PostMapping("/register")
public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> request) {
    Map<String, Object> response = new HashMap<>();
    try {
        String name = (String) request.get("name");
        String email = request.get("email") != null ? ((String) request.get("email")).toLowerCase().trim() : null;
        String password = (String) request.get("password");
        String phone = (String) request.get("phone");
        String location = (String) request.get("location"); // ⭐ Frontend sends "location", not "address"
        
        System.out.println("📝 Registration request for: " + email);
        System.out.println("📝 Fields received: name=" + name + ", email=" + email + ", phone=" + phone);
        
        // Validate inputs (OTP already verified, so no need to check it here)
        if (name == null || name.trim().isEmpty() || 
            email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty() || 
            phone == null || phone.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Name, email, password and phone are required");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Check if temp user exists (from OTP flow)
        Optional<User> existingUser = userRepository.findByEmail(email);
        
        if (!existingUser.isPresent()) {
            response.put("success", false);
            response.put("message", "Please verify OTP first");
            return ResponseEntity.badRequest().body(response);
        }
        
        User user = existingUser.get();
        
        // Check if already fully registered
        if (user.getEmailVerified() != null && user.getEmailVerified() && 
            user.getName() != null && !user.getName().startsWith("TEMP_")) {
            response.put("success", false);
            response.put("message", "Email already registered");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Update with actual details
        user.setName(name);
        user.setPassword(password); // ⚠️ Hash password in production
        user.setPhone(phone);
        user.setAddress(location); // ⭐ Map "location" to "address" field
        user.setEmailVerified(true);
        user.setOtp(null); // Clear OTP
        user.setOtpExpiry(null);
        user.setWalletBalance(1000.0); // Default wallet balance
        
        User savedUser = userRepository.save(user);
        
        System.out.println("✅ User registered: " + savedUser.getUserId());
        
        response.put("success", true);
        response.put("message", "Registration successful");
        response.put("userId", savedUser.getUserId());
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.err.println("❌ Registration error: " + e.getMessage());
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Registration failed: " + e.getMessage());
        return ResponseEntity.status(500).body(response);
    }
}

    // ========================================
    // VERIFY OTP - UPDATED
    // ========================================
   @PostMapping("/verify-otp")
public ResponseEntity<Map<String, Object>> verifyOTP(@RequestBody Map<String, String> request) {
    Map<String, Object> response = new HashMap<>();
    try {
        String email = request.get("email");
        String otp = request.get("otp");
        
        if (email == null || otp == null) {
            response.put("success", false);
            response.put("message", "Email and OTP required");
            return ResponseEntity.badRequest().body(response);
        }
        
        email = email.toLowerCase().trim();
        otp = otp.trim();
        
        System.out.println("📧 Verifying OTP for: " + email);
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (!userOpt.isPresent()) {
            System.err.println("❌ No user found for: " + email);
            response.put("success", false);
            response.put("message", "No OTP request found");
            return ResponseEntity.badRequest().body(response);
        }
        
        User user = userOpt.get();
        
        if (user.getOtp() == null) {
            System.err.println("❌ No OTP found for: " + email);
            response.put("success", false);
            response.put("message", "Invalid or expired OTP");
            return ResponseEntity.badRequest().body(response);
        }
        
        System.out.println("📝 Stored OTP: " + user.getOtp());
        System.out.println("📝 Received OTP: " + otp);
        
        // Verify OTP
        if (!otp.equals(user.getOtp())) {
            System.err.println("❌ OTP mismatch");
            response.put("success", false);
            response.put("message", "Invalid OTP");
            return ResponseEntity.ok(response);
        }
        
        // Check expiry
        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            System.err.println("❌ OTP expired");
            response.put("success", false);
            response.put("message", "OTP has expired");
            return ResponseEntity.ok(response);
        }
        
        System.out.println("✅ OTP verified for: " + email);
        
        // Don't clear OTP yet - wait for full registration
        // Just return success
        response.put("success", true);
        response.put("message", "OTP verified successfully");
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.err.println("❌ Error: " + e.getMessage());
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Verification failed");
        return ResponseEntity.status(500).body(response);
    }
}

    // ========================================
    // EXISTING ENDPOINTS (NO CHANGES)
    // ========================================
    
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(user);
    }
    
    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable Integer userId, @RequestBody User user) {
        User updatedUser = userService.updateUser(userId, user);
        return ResponseEntity.ok(updatedUser);
    }
    
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Integer userId) {
        userService.deleteUser(userId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        return ResponseEntity.ok(response);
    }
//     @DeleteMapping("/users/{userId}")
// public ResponseEntity<?> deleteUser(@PathVariable Integer userId) {
//     try {
//         userService.deleteUser(userId);
//         return ResponseEntity.ok(Map.of("success", true));
//     } catch (Exception e) {
//         return ResponseEntity.status(400).body(Map.of("success", false, "message", e.getMessage()));
//     }
}


