package com.securevault.service;

import com.securevault.entity.AuditLog;
import com.securevault.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void recordActivity(
            String userEmail,
            String action,
            String status,
            String details) {

        AuditLog log = new AuditLog();

        log.setUserEmail(userEmail);
        log.setAction(action);
        log.setStatus(status);
        log.setDetails(details);

        auditLogRepository.save(log);
    }
}
