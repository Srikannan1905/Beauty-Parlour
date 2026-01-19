package com.example.beauty.service;

import com.example.beauty.dto.AppointmentDTO;
import com.example.beauty.model.AppointmentStatus;
import com.example.beauty.repository.AppointmentRepository;
import com.example.beauty.repository.PaymentRepository;
import com.example.beauty.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public DashboardService(AppointmentRepository appointmentRepository,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);
        OffsetDateTime endOfDay = startOfDay.plusDays(1);
        OffsetDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // Today's statistics
        dashboard.put("todayAppointments", appointmentRepository.countAppointmentsByDateRange(startOfDay, endOfDay));
        dashboard.put("todayRevenue", paymentRepository.getTotalRevenue(startOfDay, endOfDay, com.example.beauty.model.PaymentStatus.COMPLETED));

        // Monthly statistics
        dashboard.put("monthlyAppointments", appointmentRepository.countAppointmentsByDateRange(startOfMonth, now));
        dashboard.put("monthlyRevenue", paymentRepository.getTotalRevenue(startOfMonth, now, com.example.beauty.model.PaymentStatus.COMPLETED));

        // Customer count
        dashboard.put("totalCustomers", userRepository.count());

        // Pending appointments
        List<AppointmentDTO> pendingAppointments = appointmentRepository.findByStatus(AppointmentStatus.PENDING).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        dashboard.put("pendingAppointments", pendingAppointments);

        return dashboard;
    }

    public Map<String, Object> getRevenueReport(OffsetDateTime startDate, OffsetDateTime endDate) {
        Map<String, Object> report = new HashMap<>();

        BigDecimal totalRevenue = paymentRepository.getTotalRevenue(startDate, endDate, com.example.beauty.model.PaymentStatus.COMPLETED);
        Long completedPayments = paymentRepository.countCompletedPayments(startDate, endDate, com.example.beauty.model.PaymentStatus.COMPLETED);
        Long totalAppointments = appointmentRepository.countAppointmentsByDateRange(startDate, endDate);

        report.put("totalRevenue", totalRevenue);
        report.put("completedPayments", completedPayments);
        report.put("totalAppointments", totalAppointments);
        report.put("averageOrderValue", completedPayments > 0 ? 
                totalRevenue.divide(BigDecimal.valueOf(completedPayments), 2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO);

        return report;
    }

    private AppointmentDTO mapToDTO(com.example.beauty.model.Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setServiceId(appointment.getService().getId());
        dto.setServiceName(appointment.getService().getName());
        dto.setCustomerId(appointment.getCustomer().getId());
        dto.setCustomerName(appointment.getCustomer().getFullName());
        if (appointment.getStaff() != null) {
            dto.setStaffId(appointment.getStaff().getId());
            dto.setStaffName(appointment.getStaff().getUser().getFullName());
        }
        dto.setStartTime(appointment.getStartTime());
        dto.setEndTime(appointment.getEndTime());
        dto.setStatus(appointment.getStatus());
        dto.setNotes(appointment.getNotes());
        dto.setCreatedAt(appointment.getCreatedAt());
        return dto;
    }
}
