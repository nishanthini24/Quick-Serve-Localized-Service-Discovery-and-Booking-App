package com.quickserve.service;

import com.quickserve.entity.Booking;
import com.quickserve.entity.ServiceProvider;
import com.quickserve.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private ServiceProviderService providerService;
    
    @Autowired
    private NotificationService notificationService;
    
    public Booking createBooking(Booking booking) {
        try {
            ServiceProvider provider = providerService.getProviderById(booking.getProviderId());
            booking.setTotalCost(provider.getServiceCost());
            booking.setStatus("pending");
            booking.setCreatedAt(LocalDateTime.now());
            booking.setUpdatedAt(LocalDateTime.now());
            
            Booking savedBooking = bookingRepository.save(booking);
            
            try {
                String message = "🔔 New booking #" + savedBooking.getBookingId() + 
                                " for " + booking.getServiceType();
                notificationService.sendNotificationToProvider(provider.getProviderId(), message);
            } catch (Exception e) {
                System.err.println("⚠️ Notification failed: " + e.getMessage());
            }
            
            return savedBooking;
        } catch (Exception e) {
            throw new RuntimeException("Booking creation failed: " + e.getMessage());
        }
    }
    
    public Booking updateBookingStatus(Integer bookingId, String status) {
        try {
            Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
            
            booking.setStatus(status);
            booking.setUpdatedAt(LocalDateTime.now());
            
            Booking updated = bookingRepository.save(booking);
            
            try {
                notificationService.sendBookingStatusNotification(
                    booking.getUserId(),
                    bookingId,
                    status,
                    booking.getServiceType()
                );
            } catch (Exception e) {
                System.err.println("⚠️ Notification failed: " + e.getMessage());
            }
            
            return updated;
        } catch (Exception e) {
            throw new RuntimeException("Status update failed: " + e.getMessage());
        }
    }
    
    public Booking getBookingById(Integer bookingId) {
        return bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
    }
    
    public List<Booking> getUserBookings(Integer userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<Booking> getProviderBookings(Integer providerId) {
        return bookingRepository.findByProviderIdOrderByCreatedAtDesc(providerId);
    }
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public void deleteBooking(Integer bookingId) {
        bookingRepository.deleteById(bookingId);
    }
}

