package com.example.beauty.service;

import com.example.beauty.dto.PaymentRequest;
import com.example.beauty.dto.PaymentResponse;
import com.example.beauty.model.*;
import com.example.beauty.repository.AppointmentRepository;
import com.example.beauty.repository.PaymentRepository;
import com.example.beauty.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public PaymentService(PaymentRepository paymentRepository,
                         AppointmentRepository appointmentRepository,
                         UserRepository userRepository,
                         AuditLogService auditLogService) {
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request, User customer) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Payment payment = new Payment();
        payment.setAppointment(appointment);
        payment.setCustomer(customer);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setNotes(request.getNotes());

        Payment savedPayment = paymentRepository.save(payment);
        
        auditLogService.log(customer, "CREATE_PAYMENT", "Payment", savedPayment.getId(),
                "Payment created for appointment: " + appointment.getId());

        return mapToResponse(savedPayment);
    }

    @Transactional
    public PaymentResponse processPayment(Long paymentId, User user) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new RuntimeException("Payment already completed");
        }

        // Mock payment processing
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(OffsetDateTime.now());
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString());

        // Add loyalty points (10 points per 100 rupees spent)
        int pointsEarned = payment.getAmount().divide(BigDecimal.valueOf(100), java.math.RoundingMode.DOWN).intValue() * 10;
        User customer = payment.getCustomer();
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsEarned);
        userRepository.save(customer);

        Payment savedPayment = paymentRepository.save(payment);
        
        auditLogService.log(user, "COMPLETE_PAYMENT", "Payment", savedPayment.getId(),
                "Payment completed. Loyalty points earned: " + pointsEarned);

        return mapToResponse(savedPayment);
    }

    public List<PaymentResponse> getCustomerPayments(User customer) {
        return paymentRepository.findByCustomer(customer).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalRevenue(OffsetDateTime startDate, OffsetDateTime endDate) {
        BigDecimal revenue = paymentRepository.getTotalRevenue(startDate, endDate, PaymentStatus.COMPLETED);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    public List<PaymentResponse> getPaymentsByDateRange(OffsetDateTime startDate, OffsetDateTime endDate) {
        return paymentRepository.findPaymentsByDateRange(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setAppointmentId(payment.getAppointment() != null ? payment.getAppointment().getId() : null);
        response.setCustomerId(payment.getCustomer().getId());
        response.setCustomerName(payment.getCustomer().getFullName());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setNotes(payment.getNotes());
        response.setCreatedAt(payment.getCreatedAt());
        response.setPaidAt(payment.getPaidAt());
        return response;
    }
}
