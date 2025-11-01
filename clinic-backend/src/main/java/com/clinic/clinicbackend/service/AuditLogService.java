package com.clinic.clinicbackend.service;

import com.clinic.clinicbackend.dto.AuditLogDto;
import com.clinic.clinicbackend.model.AuditLog;
import com.clinic.clinicbackend.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void logAction(String userEmail, String action) {
        AuditLog log = new AuditLog();
        log.setUserEmail(userEmail);
        log.setAction(action);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    private AuditLogDto convertToDto(AuditLog log) {
        AuditLogDto dto = new AuditLogDto();
        dto.setId(log.getId());
        dto.setUser(log.getUserEmail());
        dto.setAction(log.getAction());
        dto.setTimestamp(log.getTimestamp());
        return dto;
    }

    public List<AuditLogDto> getAuditLogs() {
        return auditLogRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}