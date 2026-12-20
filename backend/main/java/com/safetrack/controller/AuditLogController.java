package com.safetrack.controller;

import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.AuditLogResponse;
import com.safetrack.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Audit trail visibility")
@SecurityRequirement(name = "BearerAuth")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final com.safetrack.util.SecurityUtils securityUtils;
    private final com.safetrack.repository.IncidentRepository incidentRepository;

    @GetMapping
    @Operation(summary = "Get audit logs for an entity")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogs(
            @RequestParam String entityType,
            @RequestParam Long entityId) {

        boolean allowed = false;

        // Admins, Safety Officers and Managers may view any audit logs
        if (securityUtils.isAdmin() || securityUtils.isSafetyOfficer() || securityUtils.isManager()) {
            allowed = true;
        }

        // If requesting INCIDENT logs, allow the user who reported the incident to view its audit trail
        if (!allowed && "INCIDENT".equalsIgnoreCase(entityType)) {
            var incidentOpt = incidentRepository.findById(entityId);
            if (incidentOpt.isPresent()) {
                var incident = incidentOpt.get();
                try {
                    var current = securityUtils.getCurrentUser();
                    if (incident.getReportedBy() != null && incident.getReportedBy().getId().equals(current.getId())) {
                        allowed = true;
                    }
                } catch (Exception ignored) {
                    // If there's no authenticated user, fall through to forbidden
                }
            }
        }

        if (!allowed) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Not authorised to view audit logs for this entity."));
        }

        return ResponseEntity.ok(ApiResponse.success(auditLogService.getAuditLogs(entityType, entityId)));
    }

    @GetMapping("/type/{entityType}")
    @Operation(summary = "Get all logs for an entity type")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogsByType(@PathVariable String entityType) {
        return ResponseEntity.ok(ApiResponse.success(auditLogService.getAuditLogsByType(entityType)));
    }

    @GetMapping("/user/{actorEmail}")
    @Operation(summary = "Get audit logs by user")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getAuditLogsByUser(@PathVariable String actorEmail) {
        return ResponseEntity.ok(ApiResponse.success(auditLogService.getAuditLogsByUser(actorEmail)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search audit logs by filters (date range, reference id)")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> searchAuditLogs(
            @RequestParam String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String referenceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        var results = auditLogService.getAuditLogsWithFilters(entityType, entityId, referenceId, dateFrom, dateTo);
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}