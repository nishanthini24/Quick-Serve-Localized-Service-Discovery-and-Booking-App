package com.quickserve;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class QuickServeApplication {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("🚀 STARTING QUICKSERVE APPLICATION");
        System.out.println("========================================");
        
        SpringApplication.run(QuickServeApplication.class, args);
        
        System.out.println("========================================");
        System.out.println("✅ QUICKSERVE APPLICATION STARTED");
        System.out.println("📍 Server: http://localhost:8080");
        System.out.println("📊 Database: quickdb");
        System.out.println("========================================");
    }
    
}