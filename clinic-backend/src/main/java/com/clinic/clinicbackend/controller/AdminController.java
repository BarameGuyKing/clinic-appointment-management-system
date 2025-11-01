package com.clinic.clinicbackend.controller;

import com.clinic.clinicbackend.dto.*;
import com.clinic.clinicbackend.service.AppointmentService;
import com.clinic.clinicbackend.service.AuditLogService;
import com.clinic.clinicbackend.service.DoctorService;
import com.clinic.clinicbackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Integer id, @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUserByAdmin(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully.");
    }

    @PostMapping("/staff")
    public ResponseEntity<UserDto> createStaff(@Valid @RequestBody StaffManagementRequest request) {
        return ResponseEntity.ok(userService.createStaff(request));
    }

    @PostMapping("/doctors")
    public ResponseEntity<DoctorDto> createDoctor(@Valid @RequestBody DoctorManagementRequest request) {
        return ResponseEntity.ok(doctorService.createDoctor(request));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentDto>> getAllDepartments() {
        return ResponseEntity.ok(doctorService.getAllDepartments());
    }

    @PostMapping("/departments")
    public ResponseEntity<DepartmentDto> addDepartment(@RequestBody DepartmentDto departmentDto) {
        return ResponseEntity.ok(doctorService.addDepartment(departmentDto.getName()));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable Integer id) {
        doctorService.deleteDepartment(id);
        return ResponseEntity.ok("Department deleted successfully");
    }
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats() {
        return ResponseEntity.ok(appointmentService.getDashboardStats());
    }

    @GetMapping("/dashboard/appointment-status-counts")
    public ResponseEntity<List<AppointmentStatusCountDto>> getAppointmentStatusCounts() {
        return ResponseEntity.ok(appointmentService.getAppointmentStatusCounts());
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogDto>> getAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAuditLogs());
    }
}
