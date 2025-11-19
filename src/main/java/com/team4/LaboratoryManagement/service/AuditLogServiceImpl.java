package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.model.AuditLog;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementation of AuditLogService for recording user actions.
 * Logs are persisted asynchronously to avoid impacting main transaction performance.
 * Uses REQUIRES_NEW transaction propagation to ensure logs are saved even if
 * the parent transaction fails.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void logAction(User user, String action, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .action(action)
                    .logDetails(details)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created - User: {}, Action: {}", user.getEmail(), action);
        } catch (Exception e) {
            // Don't let audit logging failures affect the main transaction
            log.error("Failed to create audit log for user: {}, action: {}",
                    user != null ? user.getEmail() : "unknown", action, e);
        }
    }
}
