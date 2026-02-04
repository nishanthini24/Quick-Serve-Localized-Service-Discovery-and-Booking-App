package com.quickserve.repository;

import com.quickserve.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    
    List<Booking> findByUserId(Integer userId);
    List<Booking> findByUserIdOrderByCreatedAtDesc(Integer userId);
    
    List<Booking> findByProviderId(Integer providerId);
    List<Booking> findByProviderIdOrderByCreatedAtDesc(Integer providerId);
    
    List<Booking> findByStatus(String status);
    List<Booking> findByUserIdAndStatus(Integer userId, String status);
    List<Booking> findByProviderIdAndStatus(Integer providerId, String status);
    
    Long countByUserId(Integer userId);
    Long countByProviderId(Integer providerId);
    Long countByUserIdAndStatus(Integer userId, String status);
    Long countByProviderIdAndStatus(Integer providerId, String status);
    Long countByStatus(String status);
    void deleteByProviderId(Integer providerId);
void deleteByUserId(Integer userId);

    
    List<Booking> findByBookingDate(LocalDate date);
    
    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :startDate AND :endDate")
    List<Booking> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}

