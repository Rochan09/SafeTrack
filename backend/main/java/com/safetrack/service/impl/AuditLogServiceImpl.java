package com.safetrack.service.impl;

import com.safetrack.dto.response.AuditLogResponse;
import com.safetrack.entity.AuditLog;
import com.safetrack.repository.AuditLogRepository;
import com.safetrack.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import com.safetrack.repository.IncidentRepository;
import com.safetrack.entity.Incident;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ModelMapper modelMapper;
    private final IncidentRepository incidentRepository;

    @Override
    @Transactional
    public void logAction(String entityType, Long entityId, String action,
                          String actorEmail, String actorName, String details) {
        
        AuditLog auditLog = AuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .actorEmail(actorEmail)
                .actorName(actorName)
                .details(details)
                .build();
        
        auditLogRepository.save(auditLog);
        log.info("Audit log created: {} {} by {}", entityType, action, actorEmail);
    }

    @Override
    public List<AuditLogResponse> getAuditLogs(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId)
                .stream()
                .map(log -> modelMapper.map(log, AuditLogResponse.class))
                .toList();
    }

    @Override
    public List<AuditLogResponse> getAuditLogsWithFilters(String entityType, Long entityId, String referenceId, LocalDate dateFrom, LocalDate dateTo) {

        // Resolve referenceId to entityId for incidents if provided
        Long resolvedEntityId = entityId;
        if (referenceId != null && !referenceId.isBlank() && "INCIDENT".equalsIgnoreCase(entityType)) {
            Optional<Incident> incidentOpt = incidentRepository.findByReferenceId(referenceId);
            if (incidentOpt.isPresent()) {
                resolvedEntityId = incidentOpt.get().getId();
            } else {
                // No incident found -> return empty
                return List.of();
            }
        }

        LocalDateTime from = null;
        LocalDateTime to = null;
        if (dateFrom != null) {
            from = dateFrom.atStartOfDay();
        }
        if (dateTo != null) {
            // make exclusive end
            to = dateTo.plusDays(1).atStartOfDay();
        }

        List<AuditLog> results;
        if (resolvedEntityId != null && from != null && to != null) {
            results = auditLogRepository.findByEntityTypeAndEntityIdAndCreatedAtBetween(entityType, resolvedEntityId, from, to);
        } else if (resolvedEntityId != null) {
            results = auditLogRepository.findByEntityTypeAndEntityId(entityType, resolvedEntityId);
        } else if (from != null && to != null) {
            results = auditLogRepository.findByEntityTypeAndCreatedAtBetween(entityType, from, to);
        } else {
            results = auditLogRepository.findByEntityType(entityType);
        }

        return results.stream()
                .map(log -> modelMapper.map(log, AuditLogResponse.class))
                .toList();
    }

    @Override
    public List<AuditLogResponse> getAuditLogsByType(String entityType) {
        return auditLogRepository.findByEntityType(entityType)
                .stream()
                .map(log -> modelMapper.map(log, AuditLogResponse.class))
                .toList();
    }

    @Override
    public List<AuditLogResponse> getAuditLogsByUser(String actorEmail) {
        return auditLogRepository.findByActorEmail(actorEmail)
                .stream()
                .map(log -> modelMapper.map(log, AuditLogResponse.class))
                .toList();
    }
}
