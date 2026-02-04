package com.quickserve.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${otp.expiration.minutes:5}")
    private int otpExpirationMinutes;
    
    @Value("${otp.length:6}")
    private int otpLength;
    
    // Store OTPs temporarily (email -> {otp, expiryTime})
    private final ConcurrentHashMap<String, OTPData> otpStorage = new ConcurrentHashMap<>();
    
    // ========================================
    // OTP DATA CLASS
    // ========================================
    private static class OTPData {
        String otp;
        LocalDateTime expiryTime;
        
        OTPData(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
    }
    
    // ========================================
    // GENERATE OTP
    // ========================================
    private String generateOTP() {
        Random random = new Random();
        StringBuilder otp = new StringBuilder();
        
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        
        return otp.toString();
    }
    
    // ========================================
    // SEND OTP EMAIL (REAL EMAIL)
    // ========================================
    public void sendOTP(String toEmail, String userName) {
        try {
            // Generate OTP
            String otp = generateOTP();
            
            // Set expiry time
            LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(otpExpirationMinutes);
            
            // Store OTP
            otpStorage.put(toEmail, new OTPData(otp, expiryTime));
            
            // Create email
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(toEmail);
            helper.setSubject("QuickServe - Email Verification Code");
            
            // Beautiful HTML email template
            String htmlContent = getEmailTemplate(userName, otp, otpExpirationMinutes);
            helper.setText(htmlContent, true);
            
            // Send email
            mailSender.send(message);
            
            System.out.println("✅ OTP sent to: " + toEmail);
            System.out.println("🔑 OTP: " + otp + " (Expires in " + otpExpirationMinutes + " minutes)");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to send OTP: " + e.getMessage());
            throw new RuntimeException("Failed to send OTP email: " + e.getMessage());
        }
    }
    
    // ========================================
    // VERIFY OTP
    // ========================================
    public boolean verifyOTP(String email, String enteredOTP) {
        OTPData otpData = otpStorage.get(email);
        
        if (otpData == null) {
            System.out.println("❌ No OTP found for: " + email);
            return false;
        }
        
        // Check if OTP expired
        if (LocalDateTime.now().isAfter(otpData.expiryTime)) {
            otpStorage.remove(email);
            System.out.println("❌ OTP expired for: " + email);
            return false;
        }
        
        // Verify OTP
        if (otpData.otp.equals(enteredOTP)) {
            otpStorage.remove(email); // Remove after successful verification
            System.out.println("✅ OTP verified for: " + email);
            return true;
        }
        
        System.out.println("❌ Invalid OTP for: " + email);
        return false;
    }
    
    // ========================================
    // VALIDATE EMAIL FORMAT
    // ========================================
    public boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }
    
    // ========================================
    // EMAIL HTML TEMPLATE
    // ========================================
    private String getEmailTemplate(String userName, String otp, int expiryMinutes) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        padding: 20px;
                    }
                    .container {
                        max-width: 600px;
                        margin: 0 auto;
                        background: white;
                        border-radius: 20px;
                        overflow: hidden;
                        box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                    }
                    .header {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        color: white;
                        padding: 40px 20px;
                        text-align: center;
                    }
                    .header h1 {
                        margin: 0;
                        font-size: 32px;
                    }
                    .content {
                        padding: 40px 30px;
                        text-align: center;
                    }
                    .otp-box {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        color: white;
                        font-size: 48px;
                        font-weight: bold;
                        letter-spacing: 10px;
                        padding: 20px;
                        border-radius: 15px;
                        margin: 30px 0;
                        display: inline-block;
                    }
                    .message {
                        color: #555;
                        font-size: 16px;
                        line-height: 1.6;
                        margin: 20px 0;
                    }
                    .warning {
                        background: #fff3cd;
                        border-left: 4px solid #ffc107;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 5px;
                        color: #856404;
                    }
                    .footer {
                        background: #f8f9fa;
                        padding: 20px;
                        text-align: center;
                        color: #666;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🛠️ QuickServe</h1>
                        <p>Email Verification</p>
                    </div>
                    
                    <div class="content">
                        <h2>Hello %s! 👋</h2>
                        
                        <p class="message">
                            Thank you for registering with QuickServe.<br>
                            Please use the following OTP to verify your email address:
                        </p>
                        
                        <div class="otp-box">%s</div>
                        
                        <div class="warning">
                            ⚠️ This OTP will expire in <strong>%d minutes</strong>.<br>
                            Do not share this code with anyone.
                        </div>
                        
                        <p class="message">
                            If you didn't request this verification, please ignore this email.
                        </p>
                    </div>
                    
                    <div class="footer">
                        <p>© 2025 QuickServe. All rights reserved.</p>
                        <p>This is an automated email. Please do not reply.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(userName, otp, expiryMinutes);
    }
    
    // ========================================
    // CLEAR EXPIRED OTPS (Optional cleanup)
    // ========================================
    public void clearExpiredOTPs() {
        LocalDateTime now = LocalDateTime.now();
        otpStorage.entrySet().removeIf(entry -> 
            now.isAfter(entry.getValue().expiryTime)
        );
    }
    public void sendOTPEmail(String toEmail, String otp) {
    try {
        System.out.println("📧 Preparing to send email to: " + toEmail);
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("nishanthini2410@gmail.com"); // ⭐ உன் actual email
        message.setTo(toEmail);
        message.setSubject("QuickServe - Email Verification OTP");
        message.setText(
            "Dear User,\n\n" +
            "Your OTP for email verification is: " + otp + "\n\n" +
            "This OTP is valid for 5 minutes.\n\n" +
            "If you didn't request this, please ignore this email.\n\n" +
            "Thanks,\n" +
            "QuickServe Team"
        );
        
        System.out.println("📤 Sending email...");
        mailSender.send(message);
        System.out.println("✅ Email sent successfully to: " + toEmail);
        
    } catch (Exception e) {
        System.err.println("❌ Failed to send email to: " + toEmail);
        System.err.println("❌ Error type: " + e.getClass().getName());
        System.err.println("❌ Error message: " + e.getMessage());
        e.printStackTrace();
    }
}

}
