package com.clawledger.service;

import com.clawledger.common.web.RequestIdHolder;
import com.clawledger.domain.AuditLog;
import com.clawledger.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(UUID actorUserId, String actorType, String resourceType, UUID resourceId, String action, String beforeJson, String afterJson) {
        AuditLog log = new AuditLog();
        log.setActorUserId(actorUserId);
        log.setActorType(actorType);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setAction(action);
        log.setBeforeJson(beforeJson);
        log.setAfterJson(afterJson);
        log.setRequestId(RequestIdHolder.get());
        auditLogRepository.save(log);
    }
}
