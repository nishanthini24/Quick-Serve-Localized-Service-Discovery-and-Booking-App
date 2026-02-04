package com.quickserve.service;

import com.quickserve.entity.Complaint;
import com.quickserve.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ComplaintService {
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    public Complaint createComplaint(Complaint complaint) {
        return complaintRepository.save(complaint);
    }
    
    public List<Complaint> getUserComplaints(Integer userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }
    
    public Complaint updateComplaintStatus(Integer complaintId, String status, String adminResponse) {
        Complaint complaint = complaintRepository.findById(complaintId)
            .orElseThrow(() -> new RuntimeException("Complaint not found"));
        
        complaint.setStatus(status);
        complaint.setAdminResponse(adminResponse);
        
        return complaintRepository.save(complaint);
    }
}
