package com.quickserve.service;

import com.quickserve.entity.Review;
import com.quickserve.entity.ServiceProvider;
import com.quickserve.repository.ReviewRepository;
import com.quickserve.repository.ProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private ProviderRepository providerRepository;
    
    public Review createReview(Review review) {
        try {
            // Set created date
            review.setCreatedAt(LocalDateTime.now());
            
            // Validate rating
            if (review.getRating() < 1 || review.getRating() > 5) {
                throw new RuntimeException("Rating must be between 1 and 5");
            }
            
            // Save review
            Review savedReview = reviewRepository.save(review);
            System.out.println("✅ Review saved: " + savedReview.getReviewId());
            
            // Update provider rating
            updateProviderRating(review.getProviderId());
            
            return savedReview;
        } catch (Exception e) {
            System.err.println("❌ Error creating review: " + e.getMessage());
            throw new RuntimeException("Failed to create review: " + e.getMessage());
        }
    }
    
    private void updateProviderRating(Integer providerId) {
        try {
            Double avgRating = reviewRepository.calculateAverageRating(providerId);
            Long totalReviews = reviewRepository.countByProviderId(providerId);
            
            ServiceProvider provider = providerRepository.findById(providerId).orElse(null);
            if (provider != null) {
                provider.setRating(avgRating != null ? BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
                provider.setTotalReviews(totalReviews.intValue());
                providerRepository.save(provider);
                System.out.println("✅ Provider rating updated: " + avgRating);
            }
        } catch (Exception e) {
            System.err.println("⚠️ Failed to update provider rating: " + e.getMessage());
        }
    }
    
    public Review getReviewById(Integer reviewId) {
        return reviewRepository.findById(reviewId)
            .orElseThrow(() -> new RuntimeException("Review not found"));
    }
    
    public List<Review> getProviderReviews(Integer providerId) {
        return reviewRepository.findByProviderIdOrderByCreatedAtDesc(providerId);
    }
    
    public List<Review> getUserReviews(Integer userId) {
        return reviewRepository.findByUserId(userId);
    }
    
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }
    
    public void deleteReview(Integer reviewId) {
        Review review = getReviewById(reviewId);
        Integer providerId = review.getProviderId();
        reviewRepository.deleteById(reviewId);
        updateProviderRating(providerId);
    }
}
