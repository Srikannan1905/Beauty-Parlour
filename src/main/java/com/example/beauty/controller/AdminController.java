package com.example.beauty.controller;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.beauty.model.Appointment;
import com.example.beauty.model.AppointmentStatus;
import com.example.beauty.model.Role;
import com.example.beauty.model.StaffProfile;
import com.example.beauty.model.User;
import com.example.beauty.repository.AppointmentRepository;
import com.example.beauty.repository.PaymentRepository;
import com.example.beauty.repository.StaffProfileRepository;
import com.example.beauty.repository.UserRepository;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, 
                          StaffProfileRepository staffProfileRepository,
                          AppointmentRepository appointmentRepository,
                          PaymentRepository paymentRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.staffProfileRepository = staffProfileRepository;
        this.appointmentRepository = appointmentRepository;
        this.paymentRepository = paymentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        // Get statistics
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime startOfDay = now.truncatedTo(ChronoUnit.DAYS);
        OffsetDateTime startOfMonth = now.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
        
        // Count statistics
        long totalCustomers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_CUSTOMER).count();
        long totalStylists = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_STYLIST).count();
        long totalAppointments = appointmentRepository.count();
        long completedAppointments = appointmentRepository.findByStatus(AppointmentStatus.COMPLETED).size();
        long pendingAppointments = appointmentRepository.findByStatus(AppointmentStatus.PENDING).size();
        long confirmedAppointments = appointmentRepository.findByStatus(AppointmentStatus.CONFIRMED).size();
        
        // Calculate revenue (from completed appointments)
        List<Appointment> completedAppts = appointmentRepository.findByStatus(AppointmentStatus.COMPLETED);
        BigDecimal totalRevenue = completedAppts.stream()
                .map(a -> BigDecimal.valueOf(a.getService().getPriceCents()).divide(BigDecimal.valueOf(100)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalStylists", totalStylists);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("completedAppointments", completedAppointments);
        model.addAttribute("pendingAppointments", pendingAppointments);
        model.addAttribute("confirmedAppointments", confirmedAppointments);
        model.addAttribute("totalRevenue", totalRevenue);
        
        return "admin/dashboard";
    }

    // ============ Staff Management ============
    
    @GetMapping("/staff")
    public String listStaff(Model model) {
        List<User> stylists = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_STYLIST)
                .collect(Collectors.toList());
        model.addAttribute("stylists", stylists);
        model.addAttribute("newUser", new User());
        return "admin/staff-list";
    }

    @PostMapping("/staff/add")
    public String addStaff(@RequestParam String username,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String fullName,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) String specialties,
                          RedirectAttributes redirectAttributes) {
        
        // Check if username or email already exists
        if (userRepository.findByUsername(username).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Username already exists");
            return "redirect:/admin/staff";
        }
        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Email already exists");
            return "redirect:/admin/staff";
        }
        
        // Create user
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(Role.ROLE_STYLIST);
        user = userRepository.save(user);
        
        // Create staff profile
        StaffProfile staffProfile = new StaffProfile();
        staffProfile.setUser(user);
        staffProfile.setPhone(phone);
        staffProfile.setSpecialties(specialties);
        staffProfileRepository.save(staffProfile);
        
        redirectAttributes.addFlashAttribute("success", "Stylist added successfully");
        return "redirect:/admin/staff";
    }

    @GetMapping("/staff/delete/{id}")
    public String deleteStaff(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && user.getRole() == Role.ROLE_STYLIST) {
            // Check if staff has appointments
            StaffProfile staffProfile = staffProfileRepository.findByUser(user).orElse(null);
            if (staffProfile != null) {
                List<Appointment> appointments = appointmentRepository.findByStaff(staffProfile);
                if (!appointments.isEmpty()) {
                    redirectAttributes.addFlashAttribute("error", 
                        "Cannot delete stylist with existing appointments. Please reassign appointments first.");
                    return "redirect:/admin/staff";
                }
                staffProfileRepository.delete(staffProfile);
            }
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("success", "Stylist deleted successfully");
        }
        return "redirect:/admin/staff";
    }

    // ============ Customer Management ============
    
    @GetMapping("/customers")
    public String listCustomers(Model model) {
        List<User> customers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)
                .collect(Collectors.toList());
        model.addAttribute("customers", customers);
        return "admin/customer-list";
    }

    @GetMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null && user.getRole() == Role.ROLE_CUSTOMER) {
            // Check if customer has appointments
            List<Appointment> appointments = appointmentRepository.findByCustomerId(id);
            if (!appointments.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", 
                    "Cannot delete customer with existing appointments.");
                return "redirect:/admin/customers";
            }
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("success", "Customer deleted successfully");
        }
        return "redirect:/admin/customers";
    }

    // ============ Sales Dashboard ============
    
    @GetMapping("/sales")
    public String salesDashboard(Model model) {
        List<Appointment> allAppointments = appointmentRepository.findAll();
        List<Appointment> completedAppts = appointmentRepository.findByStatus(AppointmentStatus.COMPLETED);
        
        // Calculate total revenue
        BigDecimal totalRevenue = completedAppts.stream()
                .map(a -> BigDecimal.valueOf(a.getService().getPriceCents()).divide(BigDecimal.valueOf(100)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Revenue by service
        Map<String, BigDecimal> revenueByService = completedAppts.stream()
                .collect(Collectors.groupingBy(
                    a -> a.getService().getName(),
                    Collectors.reducing(BigDecimal.ZERO, 
                        a -> BigDecimal.valueOf(a.getService().getPriceCents()).divide(BigDecimal.valueOf(100)),
                        BigDecimal::add)
                ));
        
        // Appointments by status
        Map<String, Long> appointmentsByStatus = new HashMap<>();
        appointmentsByStatus.put("PENDING", (long) appointmentRepository.findByStatus(AppointmentStatus.PENDING).size());
        appointmentsByStatus.put("CONFIRMED", (long) appointmentRepository.findByStatus(AppointmentStatus.CONFIRMED).size());
        appointmentsByStatus.put("COMPLETED", (long) appointmentRepository.findByStatus(AppointmentStatus.COMPLETED).size());
        appointmentsByStatus.put("CANCELLED", (long) appointmentRepository.findByStatus(AppointmentStatus.CANCELLED).size());
        
        // Service popularity
        Map<String, Long> servicePopularity = allAppointments.stream()
                .collect(Collectors.groupingBy(
                    a -> a.getService().getName(),
                    Collectors.counting()
                ));
        
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalAppointments", allAppointments.size());
        model.addAttribute("completedAppointments", completedAppts.size());
        model.addAttribute("revenueByService", revenueByService);
        model.addAttribute("appointmentsByStatus", appointmentsByStatus);
        model.addAttribute("servicePopularity", servicePopularity);
        
        return "admin/sales-dashboard";
    }

    // ============ Stylist Performance Dashboard ============
    
    @GetMapping("/performance")
    public String performanceDashboard(Model model) {
        List<StaffProfile> allStaff = staffProfileRepository.findAll();
        List<Map<String, Object>> staffPerformance = allStaff.stream().map(staff -> {
            Map<String, Object> performance = new HashMap<>();
            performance.put("staff", staff);
            
            List<Appointment> staffAppointments = appointmentRepository.findByStaff(staff);
            List<Appointment> completed = staffAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                    .collect(Collectors.toList());
            
            performance.put("totalAppointments", staffAppointments.size());
            performance.put("completedAppointments", completed.size());
            performance.put("pendingAppointments", staffAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.PENDING).count());
            performance.put("confirmedAppointments", staffAppointments.stream()
                    .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED).count());
            
            // Revenue generated
            BigDecimal revenue = completed.stream()
                    .map(a -> BigDecimal.valueOf(a.getService().getPriceCents()).divide(BigDecimal.valueOf(100)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            performance.put("revenue", revenue);
            
            // Completion rate
            double completionRate = staffAppointments.isEmpty() ? 0 : 
                    (double) completed.size() / staffAppointments.size() * 100;
            performance.put("completionRate", String.format("%.1f", completionRate));
            
            return performance;
        }).collect(Collectors.toList());
        
        model.addAttribute("staffPerformance", staffPerformance);
        return "admin/performance-dashboard";
    }
}


