package com.clinic.clinicbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PatientManagementRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @Pattern(regexp = "^07\\d{8}$", message = "Phone number must be 10 digits and start with 07")
    @NotBlank(message = "Phone number is required")
    private String phone;
}