package com.clinic.clinicbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalAppointments;
    private long upcomingAppointments;
    private long totalUsers;
    private long totalDoctors;
}