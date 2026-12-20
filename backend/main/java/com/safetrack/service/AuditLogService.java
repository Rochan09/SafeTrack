package com.safetrack.service;

import com.safetrack.dto.response.AuditLogResponse;

import java.util.List;

public interface AuditLogService {

    /**
     * Log an action to the audit trail
     */
    void logAction(String entityType, Long entityId, String action, 
                   String actorEmail, String actorName, String details);

    /**
     * Get all audit logs for a specific entity
     */
    List<AuditLogResponse> getAuditLogs(String entityType, Long entityId);

    /**
     * Get all audit logs of a specific type (e.g., all INCIDENT changes)
     */
    List<AuditLogResponse> getAuditLogsByType(String entityType);

    /**
     * Get all actions performed by a user
     */
    List<AuditLogResponse> getAuditLogsByUser(String actorEmail);

    /**
     * Get audit logs filtered by entity type, optional entity id or reference id, and optional date range.
     */
    List<AuditLogResponse> getAuditLogsWithFilters(String entityType, Long entityId, String referenceId, java.time.LocalDate dateFrom, java.time.LocalDate dateTo);
}
