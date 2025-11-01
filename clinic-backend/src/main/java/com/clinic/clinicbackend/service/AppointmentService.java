package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.AppointmentDto;
import com.clinic.clinicbackend.dto.AppointmentStatusCountDto;
import com.clinic.clinicbackend.dto.DashboardStatsDto;
import com.clinic.clinicbackend.exception.OperationFailedException;
import com.clinic.clinicbackend.exception.ResourceNotFoundException;
import com.clinic.clinicbackend.model.*;
import com.clinic.clinicbackend.repository.AppointmentRepository;
import com.clinic.clinicbackend.repository.DoctorRepository;
import com.clinic.clinicbackend.repository.ScheduleRepository;
import com.clinic.clinicbackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    public AppointmentDto convertToDto(Appointment appointment) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setPatientId(appointment.getPatient().getId());
        dto.setPatientName(appointment.getPatient().getName());
        dto.setDoctorId(appointment.getDoctor().getId());
        dto.setDoctorName(appointment.getDoctor().getUser().getName());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setStatus(appointment.getStatus());
        return dto;
    }

    public List<LocalTime> getAvailableSlots(Integer doctorId, LocalDate date) {
        Schedule schedule = scheduleRepository.findByDoctorIdAndDate(doctorId, date).orElse(null);
        if (schedule == null) return new ArrayList<>();

        List<LocalTime> bookedTimes = appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date)
                .stream().map(Appointment::getAppointmentTime).collect(Collectors.toList());
        
        List<LocalTime> allSlots = new ArrayList<>();
        LocalTime currentTime = schedule.getStartTime();
        while (currentTime.isBefore(schedule.getEndTime())) {
            allSlots.add(currentTime);
            currentTime = currentTime.plusMinutes(schedule.getSlotDuration());
        }

        List<LocalTime> availableSlots = allSlots.stream()
                .filter(slot -> !bookedTimes.contains(slot))
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            LocalTime now = LocalTime.now();
            return availableSlots.stream()
                    .filter(slot -> slot.isAfter(now))
                    .collect(Collectors.toList());
        }
        
        return availableSlots;
    }

    public AppointmentDto createAppointment(AppointmentDto appointmentDto) {
        User patient = userRepository.findById(appointmentDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + appointmentDto.getPatientId()));
        Doctor doctor = doctorRepository.findById(appointmentDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: ".concat(appointmentDto.getDoctorId().toString())));
        List<LocalTime> availableSlots = getAvailableSlots(doctor.getId(), appointmentDto.getAppointmentDate());
        if (!availableSlots.contains(appointmentDto.getAppointmentTime())) {
            throw new OperationFailedException("The selected time slot is no longer available.");
        }
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(appointmentDto.getAppointmentDate());
        appointment.setAppointmentTime(appointmentDto.getAppointmentTime());
        appointment.setStatus("Scheduled");
        Appointment savedAppointment = appointmentRepository.save(appointment);
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        String action = String.format("Booked an appointment for patient %s with %s on %s at %s.",
                patient.getName(), doctor.getUser().getName(), savedAppointment.getAppointmentDate(), savedAppointment.getAppointmentTime());
        auditLogService.logAction(currentUserEmail, action);
        return convertToDto(savedAppointment);
    }
    
    public List<AppointmentDto> getAllAppointments() {
        return appointmentRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AppointmentDto> getAppointmentsForPatient(String email) {
        return appointmentRepository.findByPatientEmail(email).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AppointmentDto> getAppointmentsForDoctor(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Doctor doctor = doctorRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for this user"));
        return appointmentRepository.findByDoctor(doctor).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public AppointmentDto getAppointmentByIdForPatient(Integer appointmentId, String patientEmail) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));
        if (!appointment.getPatient().getEmail().equals(patientEmail)) {
            throw new AccessDeniedException("You do not have permission to view this appointment.");
        }
        return convertToDto(appointment);
    }

    public AppointmentDto updateAppointmentStatus(Integer appointmentId, String status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + appointmentId));
        String oldStatus = appointment.getStatus();
        appointment.setStatus(status);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        if (!oldStatus.equals(status)) {
            String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            String action = String.format("Updated appointment status from %s to %s for patient %s.",
                    oldStatus, status, appointment.getPatient().getName());
            auditLogService.logAction(currentUserEmail, action);
        }
        return convertToDto(updatedAppointment);
    }
    
    public DashboardStatsDto getDashboardStats() {
        long totalAppointments = appointmentRepository.count();
        long upcomingAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getAppointmentDate().isAfter(LocalDate.now().minusDays(1)) && "Scheduled".equals(a.getStatus()))
                .count();
        long totalUsers = userRepository.count();
        long totalDoctors = doctorRepository.count();
        return new DashboardStatsDto(totalAppointments, upcomingAppointments, totalUsers, totalDoctors);
    }

    public List<AppointmentStatusCountDto> getAppointmentStatusCounts() {
        return appointmentRepository.countAppointmentsByStatus().stream()
                .map(result -> {
                    AppointmentStatusCountDto dto = new AppointmentStatusCountDto();
                    dto.setName((String) result[0]);
                    dto.setValue((Long) result[1]);
                    return dto;
                }).collect(Collectors.toList());
    }

    @Scheduled(fixedRate = 60000)
    public void cancelNoShowAppointments() {
        LocalDateTime now = LocalDateTime.now();
        List<Appointment> scheduledAppointments = appointmentRepository.findAll().stream()
                .filter(a -> "Scheduled".equals(a.getStatus())).collect(Collectors.toList());
        for (Appointment appointment : scheduledAppointments) {
            LocalDateTime appointmentDateTime = LocalDateTime.of(appointment.getAppointmentDate(), appointment.getAppointmentTime());
            if (now.isAfter(appointmentDateTime.plusMinutes(5))) {
                appointment.setStatus("Cancelled");
                appointmentRepository.save(appointment);
                auditLogService.logAction("SYSTEM", "Automatically cancelled no-show appointment for patient " + appointment.getPatient().getName() + ".");
            }
        }
    }
}
