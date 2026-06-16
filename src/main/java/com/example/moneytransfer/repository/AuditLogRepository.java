package com.example.moneytransfer.repository;

import com.example.moneytransfer.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    List<AuditLogEntity> findByEntityName(String entityName);
    List<AuditLogEntity> findByPerformedBy(String performedBy);
}
