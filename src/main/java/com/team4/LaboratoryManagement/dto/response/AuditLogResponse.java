package com.team4.LaboratoryManagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for AuditLog response.
 * Used to return audit log information to the frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private Long logId;
    private Long userId;
    private String userEmail;
    private String userName;
    private String action;
    private String logDetails;
    private LocalDateTime createdAt;
}

