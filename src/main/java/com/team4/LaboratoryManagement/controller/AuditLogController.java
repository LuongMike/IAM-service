    package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.response.AuditLogResponse;
import com.team4.LaboratoryManagement.model.AuditLog;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.AuditLogRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * REST controller for audit log operations.
 * Provides endpoints for retrieving audit logs with pagination and filtering.
 * Requires ADMIN or LAB_MANAGER role.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Audit Log", description = "Audit log endpoints")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    /**
     * Retrieves audit logs with pagination, sorting and filtering.
     * Supports filtering by user ID, action type, and date range.
     *
     * @param page page number (0-based)
     * @param size page size
     * @param sort sort field and direction (e.g., "createdAt,desc")
     * @param userId optional filter by user ID
     * @param action optional filter by action type
     * @param fromDate optional filter by start date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @param toDate optional filter by end date (ISO format: yyyy-MM-dd'T'HH:mm:ss)
     * @return paginated audit logs
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_MANAGER')")
    @GetMapping("/audit-logs")
    @Operation(summary = "Get audit logs", description = "Retrieves audit logs with pagination and filtering (Admin/Lab Manager only)")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ) {
        log.info("Retrieving audit logs - page: {}, size: {}, sort: {}, userId: {}, action: {}, fromDate: {}, toDate: {}",
                page, size, sort, userId, action, fromDate, toDate);

        // Parse sort parameter (format: "field,direction")
        String[] sortParts = sort.split(",");
        String sortField = sortParts.length > 0 ? sortParts[0] : "createdAt";
        String sortDirection = sortParts.length > 1 ? sortParts[1] : "desc";
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        Sort sortObj = Sort.by(direction, sortField);
        
        Pageable pageable = PageRequest.of(page, size, sortObj);

        // Build dynamic query using Specification
        Specification<AuditLog> spec = buildSpecification(userId, action, fromDate, toDate);
        Page<AuditLog> auditLogs = auditLogRepository.findAll(spec, pageable);

        // Convert to DTO
        Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);

        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Success", response));
    }

    /**
     * Builds a JPA Specification for filtering audit logs.
     */
    private Specification<AuditLog> buildSpecification(Long userId, String action, LocalDateTime fromDate, LocalDateTime toDate) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    predicates.add(cb.equal(root.get("user"), user));
                }
            }

            if (action != null && !action.isEmpty()) {
                predicates.add(cb.equal(root.get("action"), action));
            }

            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
            }

            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Helper method to convert AuditLog entity to AuditLogResponse DTO.
     */
    private AuditLogResponse convertToResponse(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .logId(auditLog.getLogId())
                .userId(auditLog.getUser() != null ? auditLog.getUser().getId() : null)
                .userEmail(auditLog.getUser() != null ? auditLog.getUser().getEmail() : null)
                .userName(auditLog.getUser() != null ? auditLog.getUser().getFullName() : null)
                .action(auditLog.getAction())
                .logDetails(auditLog.getLogDetails())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }

}

