package com.clinic.clinicbackend.controller;

import com.clinic.clinicbackend.dto.*;
import com.clinic.clinicbackend.service.AppointmentService;
import com.clinic.clinicbackend.service.ScheduleService;
import com.clinic.clinicbackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
public class StaffController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserService userService;

    @GetMapping("/schedules")
    public ResponseEntity<List<ScheduleDto>> getAllSchedules() {
        return ResponseEntity.ok(scheduleService.getAllSchedules());
    }

    @PostMapping("/schedules")
    public ResponseEntity<ScheduleDto> createSchedule(@Valid @RequestBody ScheduleRequestDto request) {
        return ResponseEntity.ok(scheduleService.createSchedule(request));
    }

    @DeleteMapping("/schedules/{id}")
    public ResponseEntity<?> deleteSchedule(@PathVariable Integer id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.ok("Schedule deleted successfully");
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @PutMapping("/appointments/{id}/status")
    public ResponseEntity<AppointmentDto> updateAppointmentStatus(@PathVariable Integer id, @RequestBody String status) {
        return ResponseEntity.ok(appointmentService.updateAppointmentStatus(id, status));
    }

    @GetMapping("/patients")
    public ResponseEntity<List<UserDto>> getAllPatients() {
        return ResponseEntity.ok(userService.getAllPatients());
    }

    @PostMapping("/patients")
    public ResponseEntity<UserDto> createPatient(@Valid @RequestBody PatientManagementRequest request) {
        return ResponseEntity.ok(userService.createPatientByStaff(request));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<StaffDashboardStatsDto> getStaffDashboardStats() {
        return ResponseEntity.ok(userService.getStaffDashboardStats());
    }
}