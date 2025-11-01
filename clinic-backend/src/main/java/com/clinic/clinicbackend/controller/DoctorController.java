package com.clinic.clinicbackend.controller;

import com.clinic.clinicbackend.dto.AppointmentDto;
import com.clinic.clinicbackend.dto.DoctorDto;
import com.clinic.clinicbackend.dto.ScheduleDto;
import com.clinic.clinicbackend.service.AppointmentService;
import com.clinic.clinicbackend.service.DoctorService;
import com.clinic.clinicbackend.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private ScheduleService scheduleService;

    @GetMapping("/doctors/public")
    public ResponseEntity<List<DoctorDto>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    @GetMapping("/doctors/public/{id}")
    public ResponseEntity<DoctorDto> getDoctorById(@PathVariable Integer id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @GetMapping("/doctor/my-appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<AppointmentDto>> getMyAppointments(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(appointmentService.getAppointmentsForDoctor(userDetails.getUsername()));
    }

    @GetMapping("/doctor/my-schedules")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<ScheduleDto>> getMySchedules(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(scheduleService.getSchedulesForDoctor(userDetails.getUsername()));
    }
}
