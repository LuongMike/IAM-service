package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.model.User;

/**
 * Service interface for audit logging operations.
 * Records user actions for security, compliance, and troubleshooting purposes.
 * All significant user activities should be logged through this service.
 */
public interface AuditLogService {
    /**
     * Logs a user action in the audit log.
     *
     * @param user the user who performed the action
     * @param action the action performed (e.g., "LOGIN", "UPDATE_USER", "DELETE_DATA")
     * @param details additional details about the action
     */
    void logAction(User user, String action, String details);
}
