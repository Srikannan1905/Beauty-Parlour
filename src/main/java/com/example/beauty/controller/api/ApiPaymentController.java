package com.example.beauty.controller.api;

import com.example.beauty.dto.PaymentRequest;
import com.example.beauty.dto.PaymentResponse;
import com.example.beauty.model.User;
import com.example.beauty.repository.UserRepository;
import com.example.beauty.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Payment management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ApiPaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    public ApiPaymentController(PaymentService paymentService, UserRepository userRepository) {
        this.paymentService = paymentService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @Operation(summary = "Create payment", description = "Create a new payment for an appointment")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request,
                                                         Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentResponse payment = paymentService.createPayment(request, user);
        return ResponseEntity.ok(payment);
    }

    @PostMapping("/{id}/process")
    @Operation(summary = "Process payment", description = "Process a pending payment")
    public ResponseEntity<PaymentResponse> processPayment(@PathVariable Long id,
                                                          Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        PaymentResponse payment = paymentService.processPayment(id, user);
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/my-payments")
    @Operation(summary = "Get my payments", description = "Get all payments for the logged-in customer")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<PaymentResponse> payments = paymentService.getCustomerPayments(user);
        return ResponseEntity.ok(payments);
    }
}
