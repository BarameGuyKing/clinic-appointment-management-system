package com.clinic.clinicbackend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditLogDto {
    private Integer id;
    private String user;
    private String action;
    private LocalDateTime timestamp;
}