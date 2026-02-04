package com.quickserve.service;

import com.quickserve.entity.Admin;
import com.quickserve.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminService {
    
    @Autowired
    private AdminRepository adminRepository;
    
    public Admin loginAdmin(String email, String password) {
        Admin admin = adminRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        if (!admin.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }
        
        return admin;
    }
    
    public Admin getAdminById(Integer adminId) {
        return adminRepository.findById(adminId)
            .orElseThrow(() -> new RuntimeException("Admin not found"));
    }
    
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }
    
    public Admin createAdmin(Admin admin) {
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new RuntimeException("Admin email already exists");
        }
        return adminRepository.save(admin);
    }
}

