package com.example.moneytransfer.service;

import com.example.moneytransfer.entity.AuditLogEntity;
import com.example.moneytransfer.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAction(String entityName, Long entityId, String action, String performedBy, String details) {
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setEntityName(entityName);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setPerformedBy(performedBy);
        auditLog.setDetails(details);
        auditLogRepository.save(auditLog);
    }
}
