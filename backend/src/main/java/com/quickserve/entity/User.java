package com.quickserve.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")

public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;
     @Column(nullable = true) // ⭐ Allow null for temporary records
    private String name;
   
    
    @Column(nullable = true) // ⭐ Allow null for temporary records
    private String password;
    
   
    @Column(nullable = false, unique = true)
    private String email;
    
    
    private String phone;
    
    private String address;
    
    @Column(name = "profile_image_url")
    private String profileImageUrl;
    
    // ✅ EMAIL VERIFICATION FIELD
 
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    private String otp;
    
    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;
    
    @Column(name = "email_verified")
    private Boolean emailVerified = false;
    
   
    // ========================================
    // CONSTRUCTORS
    // ========================================
    
    public User() {
         // Default value
         this.createdAt = LocalDateTime.now();
        this.emailVerified = false;
        this.walletBalance = 1000.0; 
    }
    
    // ========================================
    // GETTERS AND SETTERS
    // ========================================
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getProfileImageUrl() {
        return profileImageUrl;
    }
    
    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
    
    // ✅ EMAIL VERIFICATION GETTERS/SETTERS
     public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public LocalDateTime getOtpExpiry() {
        return otpExpiry;
    }

    public void setOtpExpiry(LocalDateTime otpExpiry) {
        this.otpExpiry = otpExpiry;
    }
    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

  
    
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // ========================================
    // JPA LIFECYCLE CALLBACKS
    // ========================================
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
       
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // ========================================
    // TOSTRING (Optional - for debugging)
    // ========================================
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
               
                ", createdAt=" + createdAt +
                '}';
    }
    // inside class User
@Column(name = "wallet_balance")
private Double walletBalance = 1000.0;  // default demo balance

public Double getWalletBalance() {
    return walletBalance;
}

public void setWalletBalance(Double walletBalance) {
    this.walletBalance = walletBalance;
}



}
