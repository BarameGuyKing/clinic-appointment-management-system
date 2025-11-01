package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.DepartmentDto;
import com.clinic.clinicbackend.dto.DoctorDto;
import com.clinic.clinicbackend.dto.DoctorManagementRequest;
import com.clinic.clinicbackend.exception.DuplicateResourceException;
import com.clinic.clinicbackend.exception.OperationFailedException;
import com.clinic.clinicbackend.exception.ResourceNotFoundException;
import com.clinic.clinicbackend.model.Department;
import com.clinic.clinicbackend.model.Doctor;
import com.clinic.clinicbackend.model.Role;
import com.clinic.clinicbackend.model.User;
import com.clinic.clinicbackend.repository.DepartmentRepository;
import com.clinic.clinicbackend.repository.DoctorRepository;
import com.clinic.clinicbackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public DoctorDto convertToDto(Doctor doctor) {
        if (doctor == null || doctor.getUser() == null || doctor.getDepartment() == null) {
            return null;
        }
        DoctorDto dto = new DoctorDto();
        dto.setId(doctor.getId());
        dto.setName(doctor.getUser().getName());
        dto.setEmail(doctor.getUser().getEmail());
        dto.setDepartment(doctor.getDepartment().getName());
        dto.setBio(doctor.getBio());
        dto.setExperience(doctor.getExperience());
        dto.setImageUrl(doctor.getImageUrl());
        return dto;
    }

    public DepartmentDto convertDepartmentToDto(Department department) {
        DepartmentDto dto = new DepartmentDto();
        dto.setId(department.getId());
        dto.setName(department.getName());
        return dto;
    }

    public List<DoctorDto> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::convertToDto)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public DoctorDto getDoctorById(Integer doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
        return convertToDto(doctor);
    }

    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::convertDepartmentToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorDto createDoctor(DoctorManagementRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.getDepartmentId()));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.DOCTOR);
        user.setRegisteredDate(LocalDate.now());
        user.setActive(true);
        User savedUser = userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(savedUser);
        doctor.setDepartment(department);
        doctor.setBio(request.getBio());
        doctor.setExperience(request.getExperience());
        doctor.setImageUrl(request.getImageUrl());
        Doctor savedDoctor = doctorRepository.saveAndFlush(doctor);

        Doctor freshDoctor = doctorRepository.findById(savedDoctor.getId())
            .orElseThrow(() -> new OperationFailedException("Failed to create and retrieve new doctor."));

        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(adminEmail, "Created new DOCTOR account for " + savedUser.getEmail() + ".");

        return convertToDto(freshDoctor);
    }

    public DepartmentDto addDepartment(String departmentName) {
        Department department = new Department();
        department.setName(departmentName);
        Department savedDepartment = departmentRepository.save(department);
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(adminEmail, "Added new department: " + savedDepartment.getName() + ".");
        return convertDepartmentToDto(savedDepartment);
    }

    public void deleteDepartment(Integer departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + departmentId));

        if (doctorRepository.findAll().stream().anyMatch(d -> d.getDepartment() != null && d.getDepartment().getId().equals(departmentId))) {
            throw new OperationFailedException("Cannot delete department as it is currently assigned to one or more staff members.");
        }
        departmentRepository.deleteById(departmentId);
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(adminEmail, "Deleted department: " + department.getName() + ".");
    }
}
