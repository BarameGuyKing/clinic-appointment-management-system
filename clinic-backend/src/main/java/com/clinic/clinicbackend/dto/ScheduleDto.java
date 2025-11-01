package com.clinic.clinicbackend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ScheduleDto {
    private Integer id;
    private Integer doctorId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int slotDuration;
}