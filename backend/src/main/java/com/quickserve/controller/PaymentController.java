// package com.quickserve.controller;

// import com.quickserve.entity.Payment;
// import com.quickserve.entity.User;
// import com.quickserve.entity.Booking;
// import com.quickserve.repository.PaymentRepository;
// import com.quickserve.repository.UserRepository;
// import com.quickserve.repository.BookingRepository;

// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.util.HashMap;
// import java.util.*;
// import java.util.Optional;

// @RestController
// @RequestMapping("/api/payments")
// @CrossOrigin(origins = "http://localhost:5500")
// public class PaymentController {

//     private final PaymentRepository paymentRepository;
//     private final UserRepository userRepository;
//     private final BookingRepository bookingRepository;

//     public PaymentController(PaymentRepository paymentRepository,
//                              UserRepository userRepository,
//                              BookingRepository bookingRepository) {
//         this.paymentRepository = paymentRepository;
//         this.userRepository = userRepository;
//         this.bookingRepository = bookingRepository;
//     }

//     // Initiate demo payment (create pending payment record)
//  @PostMapping("/wallet-demo-initiate")
// public ResponseEntity<Map<String, Object>> walletDemoInitiate(@RequestBody Map<String, Object> request) {
//     Map<String, Object> response = new HashMap<>();
//     try {
//         Integer userId = Integer.valueOf(request.get("userId").toString());
//         Integer bookingId = Integer.valueOf(request.get("bookingId").toString());
//         Integer providerId = Integer.valueOf(request.get("providerId").toString());
//         Double amount = 0.0;
//         if (request.get("amount") != null) {
//             amount = Double.valueOf(request.get("amount").toString());
//         }

//         System.out.println("Payment initiation request with amount: " + amount);

//         Payment payment = new Payment();
//         payment.setUserId(userId);
//         payment.setBookingId(bookingId);
//         payment.setProviderId(providerId);
//         payment.setAmount(amount);
//         payment.setPaymentMethod("QuickServe Wallet Demo");
//         payment.setPaymentStatus("Pending");
//         payment.setTransactionId("DEMO_" + System.currentTimeMillis());
//         payment.setPaymentDate(LocalDateTime.now());

//         Payment saved = paymentRepository.save(payment);

//         response.put("success", true);
//         response.put("paymentId", saved.getPaymentId());
//         response.put("message", "Demo payment initiated");
//         return ResponseEntity.ok(response);
//     } catch (Exception e) {
//         e.printStackTrace();
//         response.put("success", false);
//         response.put("message", "Demo payment failed: " + e.getMessage());
//         return ResponseEntity.status(500).body(response);
//     }
// }


//     // Process demo payment (PIN + balance check)
//     @PostMapping("/wallet-pay")
//     public ResponseEntity<Map<String, Object>> walletPay(@RequestBody Map<String, Object> request) {
//         Map<String, Object> res = new HashMap<>();
//         try {
//             Integer userId = Integer.valueOf(request.get("userId").toString());
//             Integer bookingId = Integer.valueOf(request.get("bookingId").toString());
//             Integer providerId = Integer.valueOf(request.get("providerId").toString());
//             Double amount = Double.valueOf(request.get("amount").toString());
//             String pin = request.get("pin").toString();

//             Optional<User> userOpt = userRepository.findById(userId);
//             if (!userOpt.isPresent()) {
//                 res.put("success", false);
//                 res.put("message", "User not found");
//                 return ResponseEntity.badRequest().body(res);
//             }
//             User user = userOpt.get();

//             if (user.getWalletBalance() == null) {
//                 user.setWalletBalance(1000.0);
//             }

//             // PIN check
//             if (!pin.equals("1234")) {
//                 res.put("success", false);
//                 res.put("message", "Invalid PIN");
//                 res.put("code", "INVALID_PIN");
//                 res.put("currentBalance", user.getWalletBalance());
//                 return ResponseEntity.ok(res);
//             }

//             // Balance check
//             if (user.getWalletBalance() < amount) {
//                 res.put("success", false);
//                 res.put("message", "Insufficient wallet balance");
//                 res.put("code", "INSUFFICIENT_BALANCE");
//                 res.put("currentBalance", user.getWalletBalance());
//                 return ResponseEntity.ok(res);
//             }

//             // Deduct wallet balance
//             user.setWalletBalance(user.getWalletBalance() - amount);
//             userRepository.save(user);

//             // Create payment record
//             Payment payment = new Payment();
//             payment.setUserId(userId);
//             payment.setBookingId(bookingId);
//             payment.setProviderId(providerId);
//             payment.setAmount(amount);
//             payment.setPaymentMethod("QuickServe Wallet Demo");
//             payment.setPaymentStatus("Success");
//             payment.setTransactionId("WALLET_" + System.currentTimeMillis());
//             payment.setPaymentDate(LocalDateTime.now());

//             Payment saved = paymentRepository.save(payment);

//             // Update booking status
//             Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
//             if (bookingOpt.isPresent()) {
//                 Booking booking = bookingOpt.get();
//                 booking.setStatus("Paid");
//                 bookingRepository.save(booking);
//             }

//             res.put("success", true);
//             res.put("message", "Payment successful");
//             res.put("paymentId", saved.getPaymentId());
//             res.put("newBalance", user.getWalletBalance());
//             return ResponseEntity.ok(res);

//         } catch (Exception e) {
//             e.printStackTrace();
//             res.put("success", false);
//             res.put("message", "Payment failed: " + e.getMessage());
//             return ResponseEntity.status(500).body(res);
//         }
//     }
    
 

   

//     // ========================================
//     // GET ALL PAYMENTS (FOR ADMIN)
//     // ========================================
    
//     @GetMapping("/all")
//     public ResponseEntity<List<Payment>> getAllPayments() {
//         try {
//             System.out.println("📊 Admin requesting all payments");
//             List<Payment> payments = paymentRepository.findAll();
//             System.out.println("✅ Found " + payments.size() + " payments");
//             return ResponseEntity.ok(payments);
//         } catch (Exception e) {
//             System.err.println("❌ Error fetching all payments: " + e.getMessage());
//             e.printStackTrace();
//             return ResponseEntity.status(500).build();
//         }
//     }

//     // ========================================
//     // GET PAYMENTS BY USER ID
//     // ========================================
    
//     @GetMapping("/user/{userId}")
//     public ResponseEntity<List<Payment>> getPaymentsByUserId(@PathVariable Integer userId) {
//         try {
//             System.out.println("🔍 Getting payments for user: " + userId);
//             List<Payment> payments = paymentRepository.findByUserId(userId);
//             System.out.println("✅ Found " + payments.size() + " payments");
//             return ResponseEntity.ok(payments);
//         } catch (Exception e) {
//             System.err.println("❌ Error: " + e.getMessage());
//             e.printStackTrace();
//             return ResponseEntity.status(500).build();
//         }
//     }

//     // ========================================
//     // GET PAYMENTS BY PROVIDER ID
//     // ========================================
    
//     @GetMapping("/provider/{providerId}")
//     public ResponseEntity<List<Payment>> getPaymentsByProviderId(@PathVariable Integer providerId) {
//         try {
//             System.out.println("🔍 Getting payments for provider: " + providerId);
//             List<Payment> payments = paymentRepository.findByProviderId(providerId);
//             System.out.println("✅ Found " + payments.size() + " payments");
//             return ResponseEntity.ok(payments);
//         } catch (Exception e) {
//             System.err.println("❌ Error: " + e.getMessage());
//             return ResponseEntity.status(500).build();
//         }
//     }

//     // ========================================
//     // GET PAYMENT BY ID
//     // ========================================
    
//     @GetMapping("/{paymentId}")
//     public ResponseEntity<Payment> getPaymentById(@PathVariable Integer paymentId) {
//         try {
//             System.out.println("🔍 Getting payment by ID: " + paymentId);
//             Optional<Payment> payment = paymentRepository.findById(paymentId);
//             if (payment.isPresent()) {
//                 return ResponseEntity.ok(payment.get());
//             } else {
//                 return ResponseEntity.notFound().build();
//             }
//         } catch (Exception e) {
//             System.err.println("❌ Error: " + e.getMessage());
//             return ResponseEntity.status(500).build();
//         }
//     }

//     // ========================================
//     // GET PAYMENTS BY BOOKING ID
//     // ========================================
    
//     @GetMapping("/booking/{bookingId}")
//     public ResponseEntity<List<Payment>> getPaymentsByBookingId(@PathVariable Integer bookingId) {
//         try {
//             System.out.println("🔍 Getting payments for booking: " + bookingId);
//             List<Payment> payments = paymentRepository.findByBookingId(bookingId);
//             return ResponseEntity.ok(payments);
//         } catch (Exception e) {
//             System.err.println("❌ Error: " + e.getMessage());
//             return ResponseEntity.status(500).build();
//         }
//     }

   

  

//     // ========================================
//     // GET PAYMENT STATS FOR PROVIDER
//     // ========================================
    
//     @GetMapping("/stats/provider/{providerId}")
//     public ResponseEntity<Map<String, Object>> getProviderPaymentStats(@PathVariable Integer providerId) {
//         try {
//             List<Payment> payments = paymentRepository.findByProviderId(providerId);
            
//             Map<String, Object> stats = new HashMap<>();
            
//             BigDecimal totalEarnings = BigDecimal.ZERO;
//             long successfulPayments = 0;
            
//             for (Payment payment : payments) {
//                 if ("success".equals(payment.getPaymentStatus())) {
//                     totalEarnings = totalEarnings.add(payment.getAmount());
//                     successfulPayments++;
//                 }
//             }
            
//             stats.put("totalEarnings", totalEarnings);
//             stats.put("successfulPayments", successfulPayments);
//             stats.put("totalPayments", payments.size());
         
            
//             return ResponseEntity.ok(stats);
            
//         } catch (Exception e) {
//             return ResponseEntity.status(500).build();
//         }
//     }

//      // ========================================
//     // PROCESS REFUND (ADMIN)
//     // ========================================
    
//     @PostMapping("/refund/{paymentId}")
//     public ResponseEntity<Map<String, Object>> refundPayment(
//             @PathVariable Integer paymentId,
//             @RequestBody Map<String, Object> request
//     ) {
//         try {
//             System.out.println("💸 Processing refund for payment: " + paymentId);
            
//             Map<String, Object> response = new HashMap<>();
            
//             Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
//             if (!paymentOpt.isPresent()) {
//                 response.put("success", false);
//                 response.put("message", "Payment not found");
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//             Payment payment = paymentOpt.get();
            
//             if (!"success".equals(payment.getPaymentStatus())) {
//                 response.put("success", false);
//                 response.put("message", "Only successful payments can be refunded");
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//             if (payment.getRefundAmount() != null) {
//                 response.put("success", false);
//                 response.put("message", "Payment already refunded");
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//             BigDecimal refundAmount = new BigDecimal(request.get("refundAmount").toString());
//             String refundReason = request.get("refundReason").toString();
            
//             if (refundAmount.compareTo(payment.getAmount()) > 0) {
//                 response.put("success", false);
//                 response.put("message", "Refund amount cannot exceed payment amount");
//                 return ResponseEntity.badRequest().body(response);
//             }
            
//             // Update payment with refund info
//             payment.setRefundAmount(refundAmount);
//             payment.setRefundReason(refundReason);
//             payment.setRefundDate(LocalDateTime.now());
//             payment.setPaymentStatus("refunded");
            
//             paymentRepository.save(payment);
            
//             System.out.println("✅ Refund processed: ₹" + refundAmount);
            
//             response.put("success", true);
//             response.put("message", "Refund processed successfully");
//             response.put("refundAmount", refundAmount);
//             response.put("refundDate", payment.getRefundDate());
            
//             return ResponseEntity.ok(response);
            
//         } catch (Exception e) {
//             System.err.println("❌ Refund failed: " + e.getMessage());
//             e.printStackTrace();
//             Map<String, Object> response = new HashMap<>();
//             response.put("success", false);
//             response.put("message", "Refund failed: " + e.getMessage());
//             return ResponseEntity.status(500).body(response);
//         }
//     }
   

// }
package com.quickserve.controller;

import com.quickserve.entity.Payment;
import com.quickserve.entity.User;
import com.quickserve.entity.Booking;
import com.quickserve.repository.PaymentRepository;
import com.quickserve.repository.UserRepository;
import com.quickserve.repository.BookingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:5500")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public PaymentController(PaymentRepository paymentRepository,
                           UserRepository userRepository,
                           BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // Initiate demo payment (create pending payment record)
    @PostMapping("/wallet-demo-initiate")
    public ResponseEntity<Map<String, Object>> walletDemoInitiate(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer userId = Integer.valueOf(request.get("userId").toString());
            Integer bookingId = Integer.valueOf(request.get("bookingId").toString());
            Integer providerId = Integer.valueOf(request.get("providerId").toString());
            Double amount = 0.0;
            if (request.get("amount") != null) {
                amount = Double.valueOf(request.get("amount").toString());
            }

            System.out.println("Payment initiation request with amount: " + amount);

            Payment payment = new Payment();
            payment.setUserId(userId);
            payment.setBookingId(bookingId);
            payment.setProviderId(providerId);
            payment.setAmount(amount);
            payment.setPaymentMethod("QuickServe Wallet Demo");
            payment.setPaymentStatus("Pending");
            payment.setTransactionId("DEMO_" + System.currentTimeMillis());
            payment.setPaymentDate(LocalDateTime.now());

            Payment saved = paymentRepository.save(payment);

            response.put("success", true);
            response.put("paymentId", saved.getPaymentId());
            response.put("message", "Demo payment initiated");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Demo payment failed: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
@PostMapping("/wallet-pay")
public ResponseEntity<Map<String, Object>> walletPay(@RequestBody Map<String, Object> request) {
    Map<String, Object> res = new HashMap<>();
    try {
        Integer userId = Integer.valueOf(request.get("userId").toString());
        Integer bookingId = Integer.valueOf(request.get("bookingId").toString());
        Integer providerId = Integer.valueOf(request.get("providerId").toString());
        Double amount = Double.valueOf(request.get("amount").toString());
        String pin = request.get("pin").toString();

        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            res.put("success", false);
            res.put("message", "User not found");
            return ResponseEntity.badRequest().body(res);
        }
        User user = userOpt.get();
         
        if (user.getWalletBalance() == null) {
            user.setWalletBalance(1000.0);
        }

        // PIN check
        if (!pin.equals("1234")) {
            res.put("success", false);
            res.put("message", "Invalid PIN");
            res.put("code", "INVALID_PIN");
            res.put("currentBalance", user.getWalletBalance());
            return ResponseEntity.ok(res);
        }

        // Balance check
        if (user.getWalletBalance() < amount) {
            res.put("success", false);
            res.put("message", "Insufficient wallet balance");
            res.put("code", "INSUFFICIENT_BALANCE");
            res.put("currentBalance", user.getWalletBalance());
            return ResponseEntity.ok(res);
        }

        // Deduct wallet balance
        user.setWalletBalance(user.getWalletBalance() - amount);
        userRepository.save(user);

        // ⭐ FIXED: Find existing pending payment and update it
        List<Payment> existingPayments = paymentRepository.findByBookingId(bookingId);
        Payment payment = null;
        
        for (Payment p : existingPayments) {
            if ("Pending".equals(p.getPaymentStatus())) {
                payment = p;
                break;
            }
        }
        
        // If no pending payment found, create new one
        if (payment == null) {
            payment = new Payment();
            payment.setUserId(userId);
            payment.setBookingId(bookingId);
            payment.setProviderId(providerId);
            payment.setAmount(amount);
            payment.setPaymentMethod("QuickServe Wallet Demo");
            payment.setTransactionId("WALLET_" + System.currentTimeMillis());
        }
        
        // Update payment to Success
        payment.setPaymentStatus("Success");
        payment.setPaymentDate(LocalDateTime.now());
        
        Payment saved = paymentRepository.save(payment);

        // Update booking status
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus("Paid");
            bookingRepository.save(booking);
        }

        res.put("success", true);
        res.put("message", "Payment successful");
        res.put("paymentId", saved.getPaymentId());
        res.put("newBalance", user.getWalletBalance());
        return ResponseEntity.ok(res);

    } catch (Exception e) {
        e.printStackTrace();
        res.put("success", false);
        res.put("message", "Payment failed: " + e.getMessage());
        return ResponseEntity.status(500).body(res);
    }
}


    // GET ALL PAYMENTS (FOR ADMIN)
    @GetMapping("/all")
    public ResponseEntity<List<Payment>> getAllPayments() {
        try {
            System.out.println("📊 Admin requesting all payments");
            List<Payment> payments = paymentRepository.findAll();
            System.out.println("✅ Found " + payments.size() + " payments");
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            System.err.println("❌ Error fetching all payments: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENTS BY USER ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getPaymentsByUserId(@PathVariable Integer userId) {
        try {
            System.out.println("🔍 Getting payments for user: " + userId);
            List<Payment> payments = paymentRepository.findByUserId(userId);
            System.out.println("✅ Found " + payments.size() + " payments");
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENTS BY PROVIDER ID
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Payment>> getPaymentsByProviderId(@PathVariable Integer providerId) {
        try {
            System.out.println("🔍 Getting payments for provider: " + providerId);
            List<Payment> payments = paymentRepository.findByProviderId(providerId);
            System.out.println("✅ Found " + payments.size() + " payments");
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENT BY ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Integer paymentId) {
        try {
            System.out.println("🔍 Getting payment by ID: " + paymentId);
            Optional<Payment> payment = paymentRepository.findById(paymentId);
            if (payment.isPresent()) {
                return ResponseEntity.ok(payment.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENTS BY BOOKING ID
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<Payment>> getPaymentsByBookingId(@PathVariable Integer bookingId) {
        try {
            System.out.println("🔍 Getting payments for booking: " + bookingId);
            List<Payment> payments = paymentRepository.findByBookingId(bookingId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENT STATS FOR USER
    @GetMapping("/stats/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserPaymentStats(@PathVariable Integer userId) {
        try {
            List<Payment> payments = paymentRepository.findByUserId(userId);
            Map<String, Object> stats = new HashMap<>();
            BigDecimal totalSpent = BigDecimal.ZERO;
            long successfulPayments = 0;
            long pendingPayments = 0;
            for (Payment payment : payments) {
                if ("Success".equals(payment.getPaymentStatus())) {
                    totalSpent = totalSpent.add(payment.getAmount());
                    successfulPayments++;
                } else if ("Pending".equals(payment.getPaymentStatus())) {
                    pendingPayments++;
                }
            }
            stats.put("totalSpent", totalSpent);
            stats.put("successfulPayments", successfulPayments);
            stats.put("pendingPayments", pendingPayments);
            stats.put("totalPayments", payments.size());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    // GET PAYMENT STATS FOR PROVIDER
    @GetMapping("/stats/provider/{providerId}")
    public ResponseEntity<Map<String, Object>> getProviderPaymentStats(@PathVariable Integer providerId) {
        try {
            List<Payment> payments = paymentRepository.findByProviderId(providerId);
            Map<String, Object> stats = new HashMap<>();
            BigDecimal totalEarnings = BigDecimal.ZERO;
            long successfulPayments = 0;
            for (Payment payment : payments) {
                if ("Success".equals(payment.getPaymentStatus())) {
                    totalEarnings = totalEarnings.add(payment.getAmount());
                    successfulPayments++;
                }
            }
            stats.put("totalEarnings", totalEarnings);
            stats.put("successfulPayments", successfulPayments);
            stats.put("totalPayments", payments.size());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    // PROCESS REFUND (ADMIN)
    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<Map<String, Object>> refundPayment(@PathVariable Integer paymentId, @RequestBody Map<String, Object> request) {
        try {
            System.out.println("💸 Processing refund for payment: " + paymentId);
            Map<String, Object> response = new HashMap<>();
            Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
            if (!paymentOpt.isPresent()) {
                response.put("success", false);
                response.put("message", "Payment not found");
                return ResponseEntity.badRequest().body(response);
            }
            Payment payment = paymentOpt.get();
            if (!"Success".equals(payment.getPaymentStatus())) {
                response.put("success", false);
                response.put("message", "Only successful payments can be refunded");
                return ResponseEntity.badRequest().body(response);
            }
            if (payment.getRefundAmount() != null) {
                response.put("success", false);
                response.put("message", "Payment already refunded");
                return ResponseEntity.badRequest().body(response);
            }
            BigDecimal refundAmount = new BigDecimal(request.get("refundAmount").toString());
            String refundReason = request.get("refundReason").toString();
            if (refundAmount.compareTo(payment.getAmount()) > 0) {
                response.put("success", false);
                response.put("message", "Refund amount cannot exceed payment amount");
                return ResponseEntity.badRequest().body(response);
            }
            payment.setRefundAmount(refundAmount);
            payment.setRefundReason(refundReason);
            payment.setRefundDate(LocalDateTime.now());
            payment.setPaymentStatus("Refunded");
            paymentRepository.save(payment);
            System.out.println("✅ Refund processed: ₹" + refundAmount);
            response.put("success", true);
            response.put("message", "Refund processed successfully");
            response.put("refundAmount", refundAmount);
            response.put("refundDate", payment.getRefundDate());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Refund failed: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Refund failed: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
