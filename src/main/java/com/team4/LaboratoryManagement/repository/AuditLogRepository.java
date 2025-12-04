package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.AuditLog;
import com.team4.LaboratoryManagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for AuditLog entity operations.
 * Provides data access methods for audit logging and compliance tracking.
 * Supports querying logs by user, action type, and time range.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {
    /**
     * Finds all audit logs for a specific user.
     *
     * @param user the user to search logs for
     * @param pageable pagination information
     * @return page of audit logs
     */
    Page<AuditLog> findByUser(User user, Pageable pageable);

    /**
     * Finds all audit logs for a specific action.
     *
     * @param action the action to search for
     * @param pageable pagination information
     * @return page of audit logs
     */
    Page<AuditLog> findByAction(String action, Pageable pageable);

    /**
     * Finds audit logs within a date range.
     *
     * @param start start date/time
     * @param end end date/time
     * @return list of audit logs
     */
    List<AuditLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
