package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.AuthRequest;
import com.clinic.clinicbackend.dto.AuthResponse;
import com.clinic.clinicbackend.dto.RegisterRequest;
import com.clinic.clinicbackend.exception.DuplicateResourceException;
import com.clinic.clinicbackend.exception.ResourceNotFoundException;
import com.clinic.clinicbackend.model.Role;
import com.clinic.clinicbackend.model.User;
import com.clinic.clinicbackend.repository.UserRepository;
import com.clinic.clinicbackend.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuditLogService auditLogService;

    public void register(RegisterRequest registerRequest) {
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }

        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setPhone(registerRequest.getPhone());
        user.setRole(Role.PATIENT);
        user.setRegisteredDate(LocalDate.now());
        user.setActive(true);

        userRepository.save(user);

        auditLogService.logAction(user.getEmail(), "Registered a new account.");
    }

    public AuthResponse login(AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
        );

        User user = userRepository.findByEmail(authRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + authRequest.getEmail()));
        
        String jwt = jwtUtil.generateToken(user);
        return new AuthResponse(jwt);
    }
}
