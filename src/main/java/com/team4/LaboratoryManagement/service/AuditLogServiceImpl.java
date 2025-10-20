package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.model.AuditLog;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService{

    private final AuditLogRepository auditLogRepository;

    @Override
    public void logAction(User user, String action, String details) {
        AuditLog log = AuditLog.builder()
                .user(user)
                .action(action)
                .logDetails(details)
                .creatAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(log);
    }
}
