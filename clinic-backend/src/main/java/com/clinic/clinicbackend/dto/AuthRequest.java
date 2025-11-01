package com.clinic.clinicbackend.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}