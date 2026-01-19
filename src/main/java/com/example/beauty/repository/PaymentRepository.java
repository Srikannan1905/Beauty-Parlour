package com.example.beauty.repository;

import com.example.beauty.model.Payment;
import com.example.beauty.model.PaymentStatus;
import com.example.beauty.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByCustomer(User customer);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    List<Payment> findByCustomerAndStatus(User customer, PaymentStatus status);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :status AND p.paidAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenue(@Param("startDate") OffsetDateTime startDate, 
                               @Param("endDate") OffsetDateTime endDate,
                               @Param("status") PaymentStatus status);
    
    @Query("SELECT p FROM Payment p WHERE p.paidAt BETWEEN :startDate AND :endDate ORDER BY p.paidAt DESC")
    List<Payment> findPaymentsByDateRange(@Param("startDate") OffsetDateTime startDate, 
                                          @Param("endDate") OffsetDateTime endDate);
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status AND p.paidAt BETWEEN :startDate AND :endDate")
    Long countCompletedPayments(@Param("startDate") OffsetDateTime startDate, 
                                @Param("endDate") OffsetDateTime endDate,
                                @Param("status") PaymentStatus status);
}
