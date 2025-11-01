package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.*;
import com.clinic.clinicbackend.exception.DuplicateResourceException;
import com.clinic.clinicbackend.exception.OperationFailedException;
import com.clinic.clinicbackend.exception.ResourceNotFoundException;
import com.clinic.clinicbackend.model.Doctor;
import com.clinic.clinicbackend.model.Role;
import com.clinic.clinicbackend.model.User;
import com.clinic.clinicbackend.repository.AppointmentRepository;
import com.clinic.clinicbackend.repository.DoctorRepository;
import com.clinic.clinicbackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDto convertToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setPhone(user.getPhone());
        userDto.setRole(user.getRole().name());
        userDto.setActive(user.isActive());
        userDto.setRegisteredDate(user.getRegisteredDate());
        return userDto;
    }

    public UserDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found."));
        return convertToDto(user);
    }

    public void updateUserProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found to update."));

        user.setPhone(request.getPhone());
        boolean passwordChanged = false;
        if (request.getCurrentPassword() != null && !request.getCurrentPassword().isEmpty() &&
                request.getNewPassword() != null && !request.getNewPassword().isEmpty()) {
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new OperationFailedException("Invalid current password.");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            passwordChanged = true;
        }
        userRepository.save(user);
        String action = "Updated their own profile." + (passwordChanged ? " Password was changed." : "");
        auditLogService.logAction(email, action);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto updateUserByAdmin(Integer userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        StringBuilder actionLog = new StringBuilder("Admin (" + adminEmail + ") updated user " + user.getEmail() + ". ");

        if (request.getRole() != null && user.getRole() != request.getRole()) {
            actionLog.append("Changed role from ").append(user.getRole()).append(" to ").append(request.getRole()).append(". ");
            user.setRole(request.getRole());
        }
        if (request.getActive() != null && user.isActive() != request.getActive()) {
            actionLog.append("Changed status to ").append(request.getActive() ? "Active." : "Inactive.");
            user.setActive(request.getActive());
        }
        User updatedUser = userRepository.save(user);
        auditLogService.logAction(adminEmail, actionLog.toString());
        return convertToDto(updatedUser);
    }

    @Transactional
    public void deleteUser(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        
        if (user.getRole() == Role.PATIENT && appointmentRepository.existsByPatientId(userId)) {
            throw new OperationFailedException("Cannot delete patient as they have existing appointments. Please cancel their appointments first.");
        }

        if (user.getRole() == Role.DOCTOR) {
            Doctor doctor = doctorRepository.findByUser(user)
                    .orElse(null);
            if (doctor != null) {
                if(appointmentRepository.findAll().stream().anyMatch(a -> a.getDoctor().getId().equals(doctor.getId()))) {
                    throw new OperationFailedException("Cannot delete doctor as they have existing appointments.");
                }
                doctorRepository.delete(doctor);
            }
        }
        userRepository.delete(user);
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(adminEmail, "Deleted user account for " + user.getEmail() + " (Role: " + user.getRole() + ").");
    }

    public List<UserDto> getAllPatients() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.PATIENT)
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto createPatientByStaff(PatientManagementRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode("defaultPassword"));
        user.setRole(Role.PATIENT);
        user.setRegisteredDate(LocalDate.now());
        user.setActive(true);
        User savedUser = userRepository.save(user);
        String staffEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(staffEmail, "Created new patient account for " + savedUser.getEmail() + ".");
        return convertToDto(savedUser);
    }
    
    public StaffDashboardStatsDto getStaffDashboardStats() {
        LocalDate oneWeekAgo = LocalDate.now().minusWeeks(1);
        long newPatients = userRepository.countByRoleAndRegisteredDateAfter(Role.PATIENT, oneWeekAgo);
        long pendingAppointments = appointmentRepository.countByStatus("Scheduled");
        long totalActivePatients = userRepository.countByRoleAndActive(Role.PATIENT, true);
        return new StaffDashboardStatsDto(newPatients, pendingAppointments, totalActivePatients);
    }

    public UserDto createStaff(StaffManagementRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STAFF);
        user.setRegisteredDate(LocalDate.now());
        user.setActive(true);
        User savedUser = userRepository.save(user);
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        auditLogService.logAction(adminEmail, "Created new STAFF account for " + savedUser.getEmail() + ".");
        return convertToDto(savedUser);
    }
}
