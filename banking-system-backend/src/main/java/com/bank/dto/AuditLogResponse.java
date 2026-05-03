package com.bank.dto;

import com.bank.model.AuditLog;
import java.time.Instant;

public record AuditLogResponse(
        Long id,
        String actorUsername,
        String actorRole,
        String action,
        String details,
        Instant timestamp
) {
    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getActorUsername(),
                auditLog.getActorRole(),
                auditLog.getAction(),
                auditLog.getDetails(),
                auditLog.getTimestamp()
        );
    }
}
