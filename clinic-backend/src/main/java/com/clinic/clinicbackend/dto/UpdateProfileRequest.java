package com.clinic.clinicbackend.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Pattern(regexp = "^07\\d{8}$", message = "Phone number must be 10 digits and start with 07")
    private String phone;

    private String currentPassword;

    private String newPassword;
}