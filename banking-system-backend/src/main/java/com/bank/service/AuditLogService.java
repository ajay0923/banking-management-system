package com.bank.service;

import com.bank.model.AuditLog;
import com.bank.repository.AuditLogRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class AuditLogService {

    private final ApplicationEventPublisher eventPublisher;
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(ApplicationEventPublisher eventPublisher, AuditLogRepository auditLogRepository) {
        this.eventPublisher = eventPublisher;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Publishes an audit event so business actions can be saved after the main transaction commits.
     */
    public void logAsync(String actorUsername, String actorRole, String action, String details) {
        eventPublisher.publishEvent(new AuditLogEvent(actorUsername, actorRole, action, details));
    }

    /**
     * Persists the audit event in a separate async transaction once the triggering work has committed.
     */
    @Async("applicationTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void saveAfterCommit(AuditLogEvent event) {
        auditLogRepository.save(new AuditLog(
                event.actorUsername(),
                event.actorRole(),
                event.action(),
                event.details()
        ));
    }

    private record AuditLogEvent(
            String actorUsername,
            String actorRole,
            String action,
            String details
    ) {
    }
}
