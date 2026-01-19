package com.example.beauty.controller;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.beauty.dto.BookingRequest;
import com.example.beauty.model.Appointment;
import com.example.beauty.model.Role;
import com.example.beauty.model.ServiceEntity;
import com.example.beauty.model.StaffProfile;
import com.example.beauty.model.User;

import java.util.List;
import java.util.Optional;
import com.example.beauty.repository.ServiceRepository;
import com.example.beauty.repository.StaffProfileRepository;
import com.example.beauty.repository.UserRepository;
import com.example.beauty.service.BookingService;

@Controller
public class BookingController {
	private final BookingService bookingService;
	private final UserRepository userRepository;
	private final StaffProfileRepository staffRepo;
	private final ServiceRepository serviceRepository;

	public BookingController(BookingService bookingService, UserRepository userRepository,
			StaffProfileRepository staffRepo, ServiceRepository serviceRepository) {
		this.bookingService = bookingService;
		this.userRepository = userRepository;
		this.staffRepo = staffRepo;
		this.serviceRepository = serviceRepository;
	}

	@GetMapping("/book")
	public String bookForm(@RequestParam Long serviceId, Model model) {
		model.addAttribute("service", serviceRepository.findById(serviceId).orElseThrow());
		model.addAttribute("staff", staffRepo.findAll());
		model.addAttribute("booking", new BookingRequest());
		return "book";
	}

	@PostMapping("/appointments")
	public String createBooking(@ModelAttribute BookingRequest booking,
			@AuthenticationPrincipal UserDetails userDetails, Model model) {
		try {
			User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
			ServiceEntity svc = serviceRepository.findById(booking.getServiceId()).orElseThrow();
			StaffProfile preferred = null;
			if (booking.getStaffId() != null) {
				preferred = staffRepo.findById(booking.getStaffId()).orElse(null);
			}
			// Parse the datetime-local format (yyyy-MM-ddTHH:mm) and convert to OffsetDateTime
			LocalDateTime localDateTime = LocalDateTime.parse(booking.getStartTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
			OffsetDateTime start = localDateTime.atZone(ZoneId.systemDefault()).toOffsetDateTime();
			Appointment appt = bookingService.book(user.getId(), svc.getId(), start, preferred, user);
			return "redirect:/dashboard";
		} catch (Exception e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("service", serviceRepository.findById(booking.getServiceId()).orElse(null));
			model.addAttribute("staff", staffRepo.findAll());
			return "book";
		}
	}

	@GetMapping("/dashboard")
	public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
		User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
		
		// For stylists, show appointments assigned to them
		if (user.getRole() == Role.ROLE_STYLIST || user.getRole() == Role.ROLE_ADMIN) {
			Optional<StaffProfile> staffProfile = bookingService.findStaffByUser(user);
			if (staffProfile.isPresent()) {
				List<Appointment> staffAppointments = bookingService.findByStaff(staffProfile.get());
				model.addAttribute("appointments", staffAppointments);
				model.addAttribute("isStaff", true);
				return "dashboard";
			}
		}
		
		// For customers, show their own appointments
		model.addAttribute("appointments", bookingService.findByCustomer(user.getId()));
		model.addAttribute("isStaff", false);
		return "dashboard";
	}

	@GetMapping("/appointments/{id}")
	public String viewAppointment(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
		User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
		Appointment appointment = bookingService.findById(id);
		
		// Verify the appointment belongs to the user or user is admin/staff
		if (!appointment.getCustomer().getId().equals(user.getId()) 
				&& user.getRole().name().equals("ROLE_CUSTOMER")) {
			return "redirect:/dashboard";
		}
		
		model.addAttribute("appointment", appointment);
		return "appointment-detail";
	}

	@GetMapping("/appointments/cancel/{id}")
	public String cancelAppointment(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
		User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
		Appointment appointment = bookingService.findById(id);
		
		// Verify the appointment belongs to the user
		if (appointment.getCustomer().getId().equals(user.getId())) {
			bookingService.cancel(id);
		}
		
		return "redirect:/dashboard";
	}

	@GetMapping("/appointments/confirm/{id}")
	public String confirmAppointment(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
		User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
		
		// Only staff can confirm appointments
		if (user.getRole() == Role.ROLE_STYLIST || user.getRole() == Role.ROLE_ADMIN) {
			Appointment appointment = bookingService.findById(id);
			Optional<StaffProfile> staffProfile = bookingService.findStaffByUser(user);
			
			// Verify the appointment is assigned to this staff member
			if (staffProfile.isPresent() && appointment.getStaff() != null 
					&& appointment.getStaff().getId().equals(staffProfile.get().getId())) {
				bookingService.confirm(id);
			}
		}
		
		return "redirect:/dashboard";
	}

	@GetMapping("/appointments/complete/{id}")
	public String completeAppointment(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
		User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
		
		// Only staff can complete appointments
		if (user.getRole() == Role.ROLE_STYLIST || user.getRole() == Role.ROLE_ADMIN) {
			Appointment appointment = bookingService.findById(id);
			Optional<StaffProfile> staffProfile = bookingService.findStaffByUser(user);
			
			// Verify the appointment is assigned to this staff member
			if (staffProfile.isPresent() && appointment.getStaff() != null 
					&& appointment.getStaff().getId().equals(staffProfile.get().getId())) {
				bookingService.complete(id);
			}
		}
		
		return "redirect:/dashboard";
	}
}
