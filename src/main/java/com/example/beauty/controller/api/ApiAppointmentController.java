package com.example.beauty.controller.api;

import com.example.beauty.dto.AppointmentDTO;
import com.example.beauty.model.AppointmentStatus;
import com.example.beauty.model.User;
import com.example.beauty.repository.UserRepository;
import com.example.beauty.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "Appointment management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ApiAppointmentController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;

    public ApiAppointmentController(AppointmentService appointmentService,
                                   UserRepository userRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @Operation(summary = "Create appointment", description = "Create a new appointment")
    public ResponseEntity<AppointmentDTO> createAppointment(@Valid @RequestBody AppointmentDTO dto,
                                                            Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        AppointmentDTO created = appointmentService.createAppointment(dto, user);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/my-appointments")
    @Operation(summary = "Get my appointments", description = "Get all appointments for the logged-in customer")
    public ResponseEntity<List<AppointmentDTO>> getMyAppointments(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<AppointmentDTO> appointments = appointmentService.getCustomerAppointments(user);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's appointments", description = "Get all appointments scheduled for today")
    public ResponseEntity<List<AppointmentDTO>> getTodayAppointments() {
        List<AppointmentDTO> appointments = appointmentService.getTodayAppointments();
        return ResponseEntity.ok(appointments);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update appointment status", description = "Update the status of an appointment")
    public ResponseEntity<AppointmentDTO> updateStatus(@PathVariable Long id,
                                                       @RequestBody Map<String, String> request,
                                                       Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        AppointmentStatus status = AppointmentStatus.valueOf(request.get("status"));
        AppointmentDTO updated = appointmentService.updateAppointmentStatus(id, status, user);
        return ResponseEntity.ok(updated);
    }
}
