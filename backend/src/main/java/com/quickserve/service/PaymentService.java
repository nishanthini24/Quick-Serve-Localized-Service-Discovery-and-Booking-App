// package com.quickserve.service;

// import com.quickserve.entity.Booking;
// import com.quickserve.entity.Payment;
// import com.quickserve.repository.BookingRepository;
// import com.quickserve.repository.PaymentRepository;
// import com.razorpay.*;
// import org.json.JSONObject;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.util.*;

// @Service
// @Transactional
// public class PaymentService {
    
//     @Autowired
//     private PaymentRepository paymentRepository;
    
//     @Autowired
//     private BookingRepository bookingRepository;
    
//     @Autowired
//     private NotificationService notificationService;
    
//     @Value("${razorpay.key.id:rzp_test_YOUR_KEY_ID}")
//     private String razorpayKeyId;
    
//     @Value("${razorpay.key.secret:YOUR_KEY_SECRET}")
//     private String razorpayKeySecret;
    
//     private RazorpayClient razorpayClient;
    
//     public Map<String, Object> createOrder(Integer bookingId, Double amount, Integer userId, Integer providerId) {
//         Map<String, Object> response = new HashMap<>();
        
//         try {
//             if (razorpayClient == null) {
//                 razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
//             }
            
//             JSONObject orderRequest = new JSONObject();
//             orderRequest.put("amount", (int) (amount * 100));
//             orderRequest.put("currency", "INR");
//             orderRequest.put("receipt", "booking_" + bookingId);
            
//             Order order = razorpayClient.orders.create(orderRequest);
//             String orderId = order.get("id");
            
//             Payment payment = new Payment();
//             payment.setBookingId(bookingId);
//             payment.setUserId(userId);
//             payment.setProviderId(providerId);
//             payment.setAmount(BigDecimal.valueOf(amount));
//             payment.setPaymentMethod("Razorpay");
//             payment.setPaymentStatus("pending");
//             payment.setRazorpayOrderId(orderId);
//             payment.setCreatedAt(LocalDateTime.now());
            
//             paymentRepository.save(payment);
            
//             response.put("success", true);
//             response.put("orderId", orderId);
//             response.put("amount", order.get("amount"));
//             response.put("currency", order.get("currency"));
//             response.put("keyId", razorpayKeyId);
            
//         } catch (Exception e) {
//             response.put("success", false);
//             response.put("error", e.getMessage());
//         }
        
//         return response;
//     }
    
//     public Map<String, Object> verifyPayment(Map<String, String> paymentData) {
//         Map<String, Object> response = new HashMap<>();
        
//         try {
//             String orderId = paymentData.get("razorpay_order_id");
//             String paymentId = paymentData.get("razorpay_payment_id");
//             String signature = paymentData.get("razorpay_signature");
            
//             JSONObject options = new JSONObject();
//             options.put("razorpay_order_id", orderId);
//             options.put("razorpay_payment_id", paymentId);
//             options.put("razorpay_signature", signature);
            
//             boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);
            
//             if (isValid) {
//                 Optional<Payment> paymentOpt = paymentRepository.findByRazorpayOrderId(orderId);
                
//                 if (paymentOpt.isPresent()) {
//                     Payment payment = paymentOpt.get();
//                     payment.setPaymentStatus("success");
//                     payment.setRazorpayPaymentId(paymentId);
//                     payment.setRazorpaySignature(signature);
//                     payment.setTransactionId(paymentId);
//                     payment.setPaymentDate(LocalDateTime.now());
                    
//                     paymentRepository.save(payment);
                    
//                     Booking booking = bookingRepository.findById(payment.getBookingId()).orElse(null);
//                     if (booking != null) {
//                         booking.setStatus("confirmed");
//                         booking.setUpdatedAt(LocalDateTime.now());
//                         bookingRepository.save(booking);
                        
//                         notificationService.sendNotificationToUser(
//                             payment.getUserId(),
//                             "✅ Payment successful! Booking #" + booking.getBookingId() + " confirmed."
//                         );
//                         notificationService.sendNotificationToProvider(
//                             payment.getProviderId(),
//                             "💰 Payment received for booking #" + booking.getBookingId()
//                         );
//                     }
//                 }
                
//                 response.put("success", true);
//                 response.put("message", "Payment verified successfully");
//             } else {
//                 response.put("success", false);
//                 response.put("message", "Payment verification failed");
//             }
            
//         } catch (Exception e) {
//             response.put("success", false);
//             response.put("error", e.getMessage());
//         }
        
//         return response;
//     }
    
//     public Payment getPaymentById(Integer paymentId) {
//         return paymentRepository.findById(paymentId)
//             .orElseThrow(() -> new RuntimeException("Payment not found"));
//     }
    
//     public List<Payment> getUserPayments(Integer userId) {
//         return paymentRepository.findByUserIdOrderByPaymentDateDesc(userId);
//     }
    
//     public List<Payment> getProviderPayments(Integer providerId) {
//         return paymentRepository.findByProviderIdOrderByPaymentDateDesc(providerId);
//     }
    
//     public List<Payment> getAllPayments() {
//         return paymentRepository.findAll();
//     }
    
//     public Map<String, Object> getProviderEarnings(Integer providerId) {
//         Map<String, Object> earnings = new HashMap<>();
        
//         List<Payment> payments = paymentRepository.findByProviderId(providerId);
//         BigDecimal totalEarnings = paymentRepository.calculateTotalEarnings(providerId);
        
//         earnings.put("totalEarnings", totalEarnings);
//         earnings.put("paymentCount", payments.size());
//         earnings.put("payments", payments);
        
//         return earnings;
//     }
// }
