package com.clinic.clinicbackend.dto;

import lombok.Data;

@Data
public class DoctorDto {
    private Integer id;
    private String name;
    private String email;
    private String department;
    private String bio;
    private String experience;
    private String imageUrl;
}
