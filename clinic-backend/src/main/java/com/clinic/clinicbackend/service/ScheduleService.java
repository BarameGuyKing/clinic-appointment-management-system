package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.ScheduleDto;
import com.clinic.clinicbackend.dto.ScheduleRequestDto;
import com.clinic.clinicbackend.exception.ResourceNotFoundException;
import com.clinic.clinicbackend.model.Doctor;
import com.clinic.clinicbackend.model.Schedule;
import com.clinic.clinicbackend.model.User;
import com.clinic.clinicbackend.repository.DoctorRepository;
import com.clinic.clinicbackend.repository.ScheduleRepository;
import com.clinic.clinicbackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    private ScheduleDto convertToDto(Schedule schedule) {
        ScheduleDto dto = new ScheduleDto();
        dto.setId(schedule.getId());
        dto.setDoctorId(schedule.getDoctor().getId());
        dto.setDate(schedule.getDate());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());
        dto.setSlotDuration(schedule.getSlotDuration());
        return dto;
    }

    public List<ScheduleDto> getAllSchedules() {
        return scheduleRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ScheduleDto> getSchedulesForDoctor(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Doctor doctor = doctorRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for this user"));
        return scheduleRepository.findByDoctor(doctor).stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @Transactional
    public ScheduleDto createSchedule(ScheduleRequestDto request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Cannot create schedule. Doctor not found with ID: " + request.getDoctorId()));
        Schedule schedule = new Schedule();
        schedule.setDoctor(doctor);
        schedule.setDate(request.getDate());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setSlotDuration(request.getSlotDuration());
        Schedule savedSchedule = scheduleRepository.save(schedule);
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        String action = String.format("Created a new schedule for %s on %s.",
                doctor.getUser().getName(), savedSchedule.getDate());
        auditLogService.logAction(currentUserEmail, action);
        return convertToDto(savedSchedule);
    }

    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with ID: " + scheduleId));
        scheduleRepository.deleteById(scheduleId);
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        String action = String.format("Deleted a schedule for %s on %s.",
                schedule.getDoctor().getUser().getName(), schedule.getDate());
        auditLogService.logAction(currentUserEmail, action);
    }
}
