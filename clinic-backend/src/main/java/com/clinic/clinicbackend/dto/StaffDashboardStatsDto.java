package com.clinic.clinicbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StaffDashboardStatsDto {
    private long newPatientsThisWeek;
    private long pendingAppointments;
    private long totalActivePatients;
}