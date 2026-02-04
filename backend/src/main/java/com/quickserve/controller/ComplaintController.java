package com.quickserve.controller;

import com.quickserve.entity.Complaint;
import com.quickserve.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "*")
public class ComplaintController {
    
    @Autowired
    private ComplaintService complaintService;
    
    @PostMapping
    public ResponseEntity<?> createComplaint(@RequestBody Complaint complaint) {
        try {
            Complaint saved = complaintService.createComplaint(complaint);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Complaint>> getUserComplaints(@PathVariable Integer userId) {
        return ResponseEntity.ok(complaintService.getUserComplaints(userId));
    }
    
    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }
    
    @PutMapping("/{complaintId}")
    public ResponseEntity<?> updateComplaint(
            @PathVariable Integer complaintId,
            @RequestParam String status,
            @RequestParam(required = false) String adminResponse) {
        try {
            Complaint updated = complaintService.updateComplaintStatus(complaintId, status, adminResponse);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
}
