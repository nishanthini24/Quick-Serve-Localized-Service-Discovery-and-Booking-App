package com.quickserve.controller;

import com.quickserve.entity.ServiceProvider;
import com.quickserve.service.ServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/providers")
@CrossOrigin(origins = "*")
public class ProviderController {

    @Autowired
    private ServiceProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody ServiceProvider provider) {
        Map<String, Object> response = new HashMap<>();
        try {
            ServiceProvider saved = providerService.registerProvider(provider);
            response.put("success", true);
            response.put("message", "Registration successful. Waiting for admin approval.");
            response.put("provider", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(400).body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        Map<String, Object> response = new HashMap<>();
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");

            ServiceProvider provider = providerService.loginProvider(email, password);

            if (provider.getIsApproved() == null || !provider.getIsApproved()) {
                response.put("success", false);
                response.put("message", "Your account is pending admin approval. Please wait for confirmation.");
                return ResponseEntity.status(403).body(response);
            }

            response.put("success", true);
            response.put("message", "Login successful");
            response.put("provider", provider);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }

    @GetMapping("/{providerId}")
    public ResponseEntity<?> getProviderById(@PathVariable Integer providerId) {
        try {
            ServiceProvider provider = providerService.getProviderById(providerId);
            return ResponseEntity.ok(provider);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{providerId}")
    public ResponseEntity<?> updateProvider(@PathVariable Integer providerId, @RequestBody ServiceProvider providerData) {
        try {
            ServiceProvider updated = providerService.updateProvider(providerId, providerData);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    // ✅ UPDATE AVAILABILITY STATUS
@PutMapping("/{providerId}/status")
public ResponseEntity<Map<String, Object>> updateAvailability(
        @PathVariable Integer providerId,
        @RequestParam boolean isAvailable) {

    Map<String, Object> response = new HashMap<>();
    
    try {
        ServiceProvider provider = providerService.getProviderById(providerId);
        provider.setIsAvailable(isAvailable);
        ServiceProvider updated = providerService.updateProvider(providerId, provider);

        response.put("success", true);
        response.put("message", isAvailable ? "Status set to Available" : "Status set to Busy");
        response.put("provider", updated);

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        response.put("success", false);
        response.put("message", e.getMessage());
        return ResponseEntity.status(500).body(response);
    }
}


    @GetMapping
    public ResponseEntity<List<ServiceProvider>> getAllProviders() {
        return ResponseEntity.ok(providerService.getAllProviders());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ServiceProvider>> searchProviders(
            @RequestParam(required = false) String serviceType,
            @RequestParam(required = false) String location) {

        if (serviceType != null && location != null) {
            return ResponseEntity.ok(providerService.searchProviders(serviceType, location));
        } else if (serviceType != null) {
            return ResponseEntity.ok(providerService.getProvidersByServiceType(serviceType));
        } else if (location != null) {
            return ResponseEntity.ok(providerService.getProvidersByLocation(location));
        }
        return ResponseEntity.ok(providerService.getAllProviders());
    }

    @DeleteMapping("/{providerId}")
    public ResponseEntity<Map<String, Object>> deleteProvider(@PathVariable Integer providerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            providerService.deleteProvider(providerId);
            response.put("success", true);
            response.put("message", "Provider deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // ================================
    // ✅ APPROVE PROVIDER (ADMIN)
    // ================================
    @PutMapping("/{providerId}/approve")
    public ResponseEntity<Map<String, Object>> approveProvider(@PathVariable Integer providerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            ServiceProvider provider = providerService.getProviderById(providerId);
            provider.setIsApproved(true);
            provider.setApprovalDate(LocalDateTime.now());

            ServiceProvider updated = providerService.updateProvider(providerId, provider);

            response.put("success", true);
            response.put("message", "Provider approved successfully");
            response.put("provider", updated);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // ================================
    // ✅ REJECT/REVOKE PROVIDER (ADMIN)
    // ================================
    @PutMapping("/{providerId}/reject")
    public ResponseEntity<Map<String, Object>> rejectProvider(@PathVariable Integer providerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            ServiceProvider provider = providerService.getProviderById(providerId);
            provider.setIsApproved(false);
            provider.setApprovalDate(null);

            ServiceProvider updated = providerService.updateProvider(providerId, provider);

            response.put("success", true);
            response.put("message", "Provider access revoked");
            response.put("provider", updated);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
        
    }
    // @DeleteMapping("/providers/{providerId}")
// public ResponseEntity<?> deleteProvider(@PathVariable Integer providerId) {
//     try {
//         providerService.deleteProvider(providerId);
//         return ResponseEntity.ok(Map.of("success", true));
//     } catch (Exception e) {
//         return ResponseEntity.status(400).body(Map.of("success", false, "message", e.getMessage()));
//     }
// }


}
