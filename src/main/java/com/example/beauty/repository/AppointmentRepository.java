package com.example.beauty.repository;

import com.example.beauty.model.Appointment;
import com.example.beauty.model.AppointmentStatus;
import com.example.beauty.model.StaffProfile;
import com.example.beauty.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCustomerId(Long customerId);
    
    List<Appointment> findByCustomer(User customer);
    
    List<Appointment> findByStaff(StaffProfile staff);
    
    List<Appointment> findByStartTimeBetween(OffsetDateTime start, OffsetDateTime end);
    
    List<Appointment> findByStatus(AppointmentStatus status);

    @Query("select a from Appointment a where a.staff = :staff and a.status <> 'CANCELLED' and " +
           "(:start < a.endTime and :end > a.startTime)")
    List<Appointment> findOverlappingForStaff(StaffProfile staff, OffsetDateTime start, OffsetDateTime end);

    @Query("select a from Appointment a where a.status <> 'CANCELLED' and " +
           "(:start < a.endTime and :end > a.startTime)")
    List<Appointment> findOverlappingAnyStaff(OffsetDateTime start, OffsetDateTime end);
    
    @Query("SELECT a FROM Appointment a WHERE a.staff = :staff AND a.status NOT IN ('CANCELLED', 'COMPLETED') " +
           "AND ((a.startTime <= :endTime AND a.endTime >= :startTime))")
    List<Appointment> findConflictingAppointments(@Param("staff") StaffProfile staff, 
                                                   @Param("startTime") OffsetDateTime startTime,
                                                   @Param("endTime") OffsetDateTime endTime);
    
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.startTime BETWEEN :startDate AND :endDate")
    Long countAppointmentsByDateRange(@Param("startDate") OffsetDateTime startDate, 
                                      @Param("endDate") OffsetDateTime endDate);
}
