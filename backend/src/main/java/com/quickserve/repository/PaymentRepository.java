package com.quickserve.repository;

import com.quickserve.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    
    List<Payment> findByUserId(Integer userId);
    
    // Find by provider ID
    List<Payment> findByProviderId(Integer providerId);
    
    // Find by booking ID
    List<Payment> findByBookingId(Integer bookingId);
    
    // Find by payment status
    List<Payment> findByPaymentStatus(String paymentStatus);
    
    // Find by user ID and status
    List<Payment> findByUserIdAndPaymentStatus(Integer userId, String paymentStatus);
    
    // Find by provider ID and status
    List<Payment> findByProviderIdAndPaymentStatus(Integer providerId, String paymentStatus);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.providerId = :providerId AND p.paymentStatus = 'success'")
    BigDecimal calculateTotalEarnings(@Param("providerId") Integer providerId);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.userId = :userId AND p.paymentStatus = 'success'")
    BigDecimal calculateTotalSpent(@Param("userId") Integer userId);
    
    Long countByPaymentStatus(String status);
    void deleteByProviderId(Integer providerId);
void deleteByUserId(Integer userId);

}

