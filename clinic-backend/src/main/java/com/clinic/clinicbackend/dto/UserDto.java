package com.clinic.clinicbackend.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserDto {
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String role;
    private boolean active;
    private LocalDate registeredDate;
}