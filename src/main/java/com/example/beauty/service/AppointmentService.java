package com.example.beauty.service;

import com.example.beauty.dto.AppointmentDTO;
import com.example.beauty.model.*;
import com.example.beauty.repository.AppointmentRepository;
import com.example.beauty.repository.ServiceRepository;
import com.example.beauty.repository.StaffProfileRepository;
import com.example.beauty.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRepository serviceRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                            ServiceRepository serviceRepository,
                            StaffProfileRepository staffProfileRepository,
                            UserRepository userRepository,
                            AuditLogService auditLogService) {
        this.appointmentRepository = appointmentRepository;
        this.serviceRepository = serviceRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AppointmentDTO createAppointment(AppointmentDTO dto, User customer) {
        ServiceEntity service = serviceRepository.findById(dto.getServiceId())
                .orElseThrow(() -> new RuntimeException("Service not found"));

        // Auto-assign staff
        StaffProfile assignedStaff = findAvailableStaff(dto.getStartTime(), service.getDurationMinutes());
        if (assignedStaff == null) {
            throw new RuntimeException("No staff available at the requested time");
        }

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setService(service);
        appointment.setStaff(assignedStaff);
        appointment.setStartTime(dto.getStartTime());
        appointment.setEndTime(dto.getStartTime().plusMinutes(service.getDurationMinutes()));
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setNotes(dto.getNotes());

        Appointment saved = appointmentRepository.save(appointment);
        
        auditLogService.log(customer, "CREATE_APPOINTMENT", "Appointment", saved.getId(),
                "Appointment created for service: " + service.getName());

        return mapToDTO(saved);
    }

    @Transactional
    public AppointmentDTO updateAppointmentStatus(Long appointmentId, AppointmentStatus status, User user) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);
        
        auditLogService.log(user, "UPDATE_APPOINTMENT_STATUS", "Appointment", appointmentId,
                "Status updated to: " + status);

        return mapToDTO(updated);
    }

    public List<AppointmentDTO> getCustomerAppointments(User customer) {
        return appointmentRepository.findByCustomer(customer).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getStaffAppointments(StaffProfile staff) {
        return appointmentRepository.findByStaff(staff).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getTodayAppointments() {
        OffsetDateTime startOfDay = OffsetDateTime.now().withHour(0).withMinute(0).withSecond(0);
        OffsetDateTime endOfDay = startOfDay.plusDays(1);
        
        return appointmentRepository.findByStartTimeBetween(startOfDay, endOfDay).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private StaffProfile findAvailableStaff(OffsetDateTime startTime, int durationMinutes) {
        OffsetDateTime endTime = startTime.plusMinutes(durationMinutes);
        
        List<StaffProfile> allStaff = staffProfileRepository.findAll();
        
        for (StaffProfile staff : allStaff) {
            List<Appointment> conflictingAppointments = appointmentRepository
                    .findConflictingAppointments(staff, startTime, endTime);
            
            if (conflictingAppointments.isEmpty()) {
                return staff;
            }
        }
        
        return null;
    }

    private AppointmentDTO mapToDTO(Appointment appointment) {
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
