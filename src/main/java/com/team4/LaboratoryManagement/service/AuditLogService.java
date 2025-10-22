package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.model.User;

public interface AuditLogService {
    void logAction(User user, String action, String details);
}
