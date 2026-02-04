package com.quickserve.controller;

import com.quickserve.entity.Review;
import com.quickserve.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Review review) {
        try {
            System.out.println("📝 Creating review: " + review);
            
            // Validate
            if (review.getUserId() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User ID is required"));
            }
            if (review.getProviderId() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Provider ID is required"));
            }
            if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
                return ResponseEntity.badRequest().body(Map.of("error", "Rating must be between 1 and 5"));
            }
            
            Review saved = reviewService.createReview(review);
            System.out.println("✅ Review created successfully: " + saved.getReviewId());
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            System.err.println("❌ Error creating review: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{reviewId}")
    public ResponseEntity<?> getReviewById(@PathVariable Integer reviewId) {
        try {
            Review review = reviewService.getReviewById(reviewId);
            return ResponseEntity.ok(review);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Review>> getProviderReviews(@PathVariable Integer providerId) {
        return ResponseEntity.ok(reviewService.getProviderReviews(providerId));
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getUserReviews(@PathVariable Integer userId) {
        return ResponseEntity.ok(reviewService.getUserReviews(userId));
    }
    
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }
    
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Map<String, Object>> deleteReview(@PathVariable Integer reviewId) {
        Map<String, Object> response = new HashMap<>();
        try {
            reviewService.deleteReview(reviewId);
            response.put("success", true);
            response.put("message", "Review deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
