package com.clinic.clinicbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DoctorManagementRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    private String password;

    @NotNull(message = "Department ID is required")
    private Integer departmentId;
    
    private String bio;
    
    private String experience;
    
    private String imageUrl;
}
