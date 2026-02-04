package com.quickserve.repository;

import com.quickserve.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
     void deleteByProviderId(Integer providerId);
void deleteByUserId(Integer userId);
    List<Review> findByProviderId(Integer providerId);
    List<Review> findByProviderIdOrderByCreatedAtDesc(Integer providerId);
    List<Review> findByUserId(Integer userId);
    List<Review> findByBookingId(Integer bookingId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.providerId = :providerId")
    Double calculateAverageRating(@Param("providerId") Integer providerId);
    
    Long countByProviderId(Integer providerId);
    Long countByUserId(Integer userId);
   


}

