package com.clinic.clinicbackend.dto;

import com.clinic.clinicbackend.model.Role;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private Role role;
    private Boolean active;
}