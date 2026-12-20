package com.safetrack.service.impl;

import com.safetrack.dto.request.AssignIncidentRequest;
import com.safetrack.dto.request.ChangeStatusRequest;
import com.safetrack.dto.request.CreateIncidentRequest;
import com.safetrack.dto.request.IncidentFilterRequest;
import com.safetrack.dto.request.UpdateIncidentRequest;
import com.safetrack.dto.request.ApproveClosureRequest;
import com.safetrack.dto.request.RejectClosureRequest;
import com.safetrack.dto.response.AttachmentResponse;
import com.safetrack.dto.response.IncidentResponse;
import com.safetrack.dto.response.PaginatedResponse;
import com.safetrack.entity.Incident;
import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.User;
import com.safetrack.exception.BadRequestException;
import com.safetrack.exception.ResourceNotFoundException;
import com.safetrack.repository.CorrectiveActionRepository;
import com.safetrack.repository.IncidentRepository;
import com.safetrack.repository.UserRepository;
import com.safetrack.service.AuditLogService;
import com.safetrack.service.IncidentService;
import com.safetrack.service.NotificationService;
import com.safetrack.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentServiceImpl implements IncidentService {

    private static final Set<String> ALLOWED_STATUS_TRANSITIONS = Set.of(
            "NEW>TRIAGED",
            "TRIAGED>INVESTIGATING",
            "INVESTIGATING>ACTIONS_IN_PROGRESS",
            "ACTIONS_IN_PROGRESS>PENDING_CLOSURE",
            "PENDING_CLOSURE>CLOSED",
            "PENDING_CLOSURE>REJECTED",
            "REJECTED>ACTIONS_IN_PROGRESS"
    );

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public IncidentResponse createIncident(CreateIncidentRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        log.info("Creating incident '{}' by user: {}", request.getTitle(), currentUser.getEmail());

        Incident incident = Incident.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .location(request.getLocation())
                .incidentDateTime(request.getIncidentDateTime())
                .immediateActionTaken(request.getImmediateActionTaken())
                .severity(request.getSeverity())
                .reportedBy(currentUser)
                .build();

        Incident saved = incidentRepository.save(incident);
        if (!StringUtils.hasText(saved.getReferenceId())) {
            saved.setReferenceId(String.format("INC-%04d", saved.getId()));
            saved = incidentRepository.save(saved);
        }

        auditLogService.logAction("INCIDENT", saved.getId(), "CREATED",
            currentUser.getEmail(), currentUser.getName(),
            "Incident created: " + saved.getTitle());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentResponse getIncidentById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> getAllIncidents() {
        // Admins, Safety Officers and Managers see all; Employees see only their own
        if (securityUtils.isAdmin() || securityUtils.isSafetyOfficer() || securityUtils.isManager()) {
            return incidentRepository.findAllOrderByReportedDateDesc()
                    .stream().map(this::mapToResponse).toList();
        }
        return getIncidentsByCurrentUser();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> getIncidentsByCurrentUser() {
        User currentUser = securityUtils.getCurrentUser();
        return incidentRepository
                .findByReportedByIdOrderByReportedDateDesc(currentUser.getId())
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> getMyAssignedInvestigations() {
        User currentUser = securityUtils.getCurrentUser();
        return incidentRepository
                .findByAssignedToIdOrderByReportedDateDesc(currentUser.getId())
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<IncidentResponse> getIncidentsWithFilters(IncidentFilterRequest filterRequest) {
        // Validate pagination parameters
        int page = filterRequest.getPage() != null ? filterRequest.getPage() : 0;
        int pageSize = filterRequest.getPageSize() != null ? filterRequest.getPageSize() : 10;
        
        // Cap maximum page size at 100 for performance
        if (pageSize > 100) {
            pageSize = 100;
        }
        if (page < 0) {
            page = 0;
        }

        Sort.Direction sortDirection = "ASC".equalsIgnoreCase(filterRequest.getSortDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        String sortProperty = resolveSortProperty(filterRequest.getSortBy());
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(sortDirection, sortProperty));

        String searchTerm = StringUtils.hasText(filterRequest.getSearchTerm()) ? filterRequest.getSearchTerm().trim() : null;
        String location = StringUtils.hasText(filterRequest.getLocation()) ? filterRequest.getLocation().trim() : null;
        String category = StringUtils.hasText(filterRequest.getCategory()) ? filterRequest.getCategory().trim() : null;
        String type = StringUtils.hasText(filterRequest.getType()) ? filterRequest.getType().trim() : null;
        LocalDateTime dateFrom = filterRequest.getDateFrom() != null ? filterRequest.getDateFrom().atStartOfDay() : null;
        LocalDateTime dateToExclusive = filterRequest.getDateTo() != null ? filterRequest.getDateTo().plusDays(1).atStartOfDay() : null;
        
        Page<Incident> incidentPage;

        Long reportedById = null;
        if (!securityUtils.isAdmin() && !securityUtils.isSafetyOfficer() && !securityUtils.isManager()) {
            reportedById = securityUtils.getCurrentUser().getId();
        }

        incidentPage = incidentRepository.findByFilters(
            reportedById,
                searchTerm,
                location,
                category,
                type,
                filterRequest.getStatus(),
                filterRequest.getSeverity(),
                dateFrom,
                dateToExclusive,
                pageable
        );
        
        // Map Incident entities to IncidentResponse DTOs
        Page<IncidentResponse> responsePage = incidentPage.map(this::mapToResponse);
        
        return PaginatedResponse.from(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> getIncidentsForExport(IncidentFilterRequest filterRequest) {
        // Reuse same filter logic but request unpaged results
        String searchTerm = StringUtils.hasText(filterRequest.getSearchTerm()) ? filterRequest.getSearchTerm().trim() : null;
        String location = StringUtils.hasText(filterRequest.getLocation()) ? filterRequest.getLocation().trim() : null;
        String category = StringUtils.hasText(filterRequest.getCategory()) ? filterRequest.getCategory().trim() : null;
        String type = StringUtils.hasText(filterRequest.getType()) ? filterRequest.getType().trim() : null;
        java.time.LocalDateTime dateFrom = filterRequest.getDateFrom() != null ? filterRequest.getDateFrom().atStartOfDay() : null;
        java.time.LocalDateTime dateToExclusive = filterRequest.getDateTo() != null ? filterRequest.getDateTo().plusDays(1).atStartOfDay() : null;

        Long reportedById = null;
        if (!securityUtils.isAdmin() && !securityUtils.isSafetyOfficer() && !securityUtils.isManager()) {
            reportedById = securityUtils.getCurrentUser().getId();
        }

        var page = incidentRepository.findByFilters(
                reportedById,
                searchTerm,
                location,
                category,
                type,
                filterRequest.getStatus(),
                filterRequest.getSeverity(),
                dateFrom,
                dateToExclusive,
                org.springframework.data.domain.Pageable.unpaged()
        );

        return page.getContent().stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional
    public IncidentResponse updateIncident(Long id, UpdateIncidentRequest request) {
        Incident incident = findById(id);
        assertOwnerOrPrivileged(incident);

        StringBuilder auditDetails = new StringBuilder("Incident updated: " + incident.getTitle());
        
        if (StringUtils.hasText(request.getTitle()))       incident.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getDescription())) incident.setDescription(request.getDescription());
        if (StringUtils.hasText(request.getCategory()))    incident.setCategory(request.getCategory());
        if (StringUtils.hasText(request.getLocation()))    incident.setLocation(request.getLocation());
        if (request.getIncidentDateTime() != null)         incident.setIncidentDateTime(request.getIncidentDateTime());
        if (StringUtils.hasText(request.getImmediateActionTaken())) incident.setImmediateActionTaken(request.getImmediateActionTaken());
        if (request.getSeverity() != null)                 incident.setSeverity(request.getSeverity());
        
        // Track investigation field updates
        if (StringUtils.hasText(request.getRootCause())) {
            incident.setRootCause(request.getRootCause());
            auditDetails.append("; Root cause documented");
        }
        if (StringUtils.hasText(request.getInvestigationNotes())) {
            incident.setInvestigationNotes(request.getInvestigationNotes());
            auditDetails.append("; Investigation notes documented");
        }

        log.info("Updated incident id: {}", id);
        Incident saved = incidentRepository.save(incident);

        User actor = securityUtils.getCurrentUser();
        auditLogService.logAction("INCIDENT", saved.getId(), "UPDATED",
            actor.getEmail(), actor.getName(),
            auditDetails.toString());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public IncidentResponse changeIncidentStatus(Long id, ChangeStatusRequest request) {
        // Only ADMIN, SAFETY_OFFICER and MANAGER can change status, except the assigned investigator
        // may move an incident from INVESTIGATING to ACTIONS_IN_PROGRESS after documenting findings.
        Incident incident = findById(id);
        var oldStatus = incident.getStatus();

        boolean isAssignedInvestigator = incident.getAssignedTo() != null
            && incident.getAssignedTo().getId().equals(securityUtils.getCurrentUser().getId());
        boolean isAllowedInvestigatorTransition = isAssignedInvestigator && (
            (oldStatus.equals(IncidentStatus.TRIAGED) && request.getStatus().equals(IncidentStatus.INVESTIGATING)) ||
            (oldStatus.equals(IncidentStatus.TRIAGED) && request.getStatus().equals(IncidentStatus.ACTIONS_IN_PROGRESS)) ||
            (oldStatus.equals(IncidentStatus.INVESTIGATING) && request.getStatus().equals(IncidentStatus.ACTIONS_IN_PROGRESS))
        );

        if (!securityUtils.isAdmin() && !securityUtils.isSafetyOfficer() && !securityUtils.isManager() && !isAllowedInvestigatorTransition) {
            throw new BadRequestException("Only Safety Officers, Managers and Admins can change incident status.");
        }
        validateStatusTransition(oldStatus.name(), request.getStatus().name());
        
        // Validate investigation findings required before advancing into ACTIONS_IN_PROGRESS
        if ((oldStatus.equals(IncidentStatus.TRIAGED) || oldStatus.equals(IncidentStatus.INVESTIGATING))
                && request.getStatus().equals(IncidentStatus.ACTIONS_IN_PROGRESS)) {
            if (!StringUtils.hasText(incident.getRootCause())) {
                throw new BadRequestException("Root cause is required before advancing to ACTIONS IN PROGRESS status.");
            }
            if (!StringUtils.hasText(incident.getInvestigationNotes())) {
                throw new BadRequestException("Investigation notes are required before advancing to ACTIONS IN PROGRESS status.");
            }
        }

        // Generic status updates must not bypass manager closure approval endpoints.
        if (request.getStatus().equals(IncidentStatus.CLOSED) || request.getStatus().equals(IncidentStatus.REJECTED)) {
            throw new BadRequestException("Use manager closure approval actions to close or reject an incident.");
        }

        // Before sending to manager approval queue, all corrective actions must be completed.
        if (oldStatus.equals(IncidentStatus.ACTIONS_IN_PROGRESS) && request.getStatus().equals(IncidentStatus.PENDING_CLOSURE)) {
            long incompleteActions = correctiveActionRepository.countByIncidentIdAndStatusNot(id);
            if (incompleteActions > 0) {
                throw new BadRequestException("Cannot submit for closure approval: " + incompleteActions + " corrective action(s) are not yet completed.");
            }
        }
        
        log.info("Changing incident {} status from {} to {}", id, oldStatus, request.getStatus());
        incident.setStatus(request.getStatus());
        
        User actor = securityUtils.getCurrentUser();
        auditLogService.logAction("INCIDENT", incident.getId(), "STATUS_CHANGED", 
            actor.getEmail(), actor.getName(), 
            "Status changed from " + oldStatus + " to " + request.getStatus());

        // Send notification to safety officer when investigation is completed
        if ((oldStatus.equals(IncidentStatus.TRIAGED) || oldStatus.equals(IncidentStatus.INVESTIGATING))
            && request.getStatus().equals(IncidentStatus.ACTIONS_IN_PROGRESS)) {
            var safetyOfficer = userRepository.findByRoleName("ROLE_SAFETY_OFFICER").stream().findFirst().orElse(null);
            if (safetyOfficer != null) {
                log.info("Investigation completed by: {}", actor.getEmail());
                notificationService.notifyInvestigationCompleted(
                    actor,
                    incident.getTitle(),
                    incident.getId(),
                    safetyOfficer.getEmail()
                );
            }
        }
        
        return mapToResponse(incidentRepository.save(incident));
    }

    @Override
    @Transactional
    public IncidentResponse assignIncident(Long id, AssignIncidentRequest request) {
        // Only ADMIN, SAFETY_OFFICER and MANAGER can assign investigations
        if (!securityUtils.isAdmin() && !securityUtils.isSafetyOfficer() && !securityUtils.isManager()) {
            throw new BadRequestException("Only Safety Officers, Managers and Admins can assign incidents.");
        }
        
        Incident incident = findById(id);
        User investigator = userRepository.findById(request.getAssignedToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedToUserId()));
        
        incident.setAssignedTo(investigator);
        if (request.getInvestigationDueDate() != null) {
            incident.setInvestigationDueDate(request.getInvestigationDueDate());
        }
        
        log.info("Incident {} assigned to user: {} with due date: {}", 
            id, investigator.getEmail(), request.getInvestigationDueDate());
        
        User actor = securityUtils.getCurrentUser();
        auditLogService.logAction("INCIDENT", incident.getId(), "ASSIGNED", 
            actor.getEmail(), actor.getName(), 
            "Assigned to " + investigator.getName());

        notificationService.notifyInvestigationAssigned(
                investigator,
                incident.getTitle(),
                request.getInvestigationDueDate() != null ? request.getInvestigationDueDate().toString() : "Not set",
                incident.getId());
        
        return mapToResponse(incidentRepository.save(incident));
    }

    @Override
    @Transactional
    public void deleteIncident(Long id) {
        Incident incident = findById(id);
        assertOwnerOrPrivileged(incident);
        log.info("Deleting incident id: {}", id);

        User actor = securityUtils.getCurrentUser();
        auditLogService.logAction("INCIDENT", incident.getId(), "DELETED",
                actor.getEmail(), actor.getName(),
                "Incident deleted: " + incident.getTitle());

        incidentRepository.delete(incident);
    }

    @Override
    @Transactional
    public IncidentResponse approveClosure(Long id, ApproveClosureRequest request) {
        // Only MANAGER can approve closure
        if (!securityUtils.isManager()) {
            throw new BadRequestException("Only Managers can approve incident closure.");
        }

        Incident incident = findById(id);

        // Verify incident is in PENDING_CLOSURE status
        if (!incident.getStatus().equals(IncidentStatus.PENDING_CLOSURE)) {
            throw new BadRequestException("Incident must be in PENDING_CLOSURE status to approve closure.");
        }

        // Check that all corrective actions are COMPLETED
        long incompleteActions = correctiveActionRepository.countByIncidentIdAndStatusNot(id);
        if (incompleteActions > 0) {
            throw new BadRequestException("Cannot approve closure: " + incompleteActions + " corrective action(s) are not yet completed. All actions must be marked as COMPLETED before closure approval.");
        }

        // Approve closure: set status to CLOSED and clear any rejection reason
        incident.setStatus(IncidentStatus.CLOSED);
        incident.setClosureRejectionReason(null);

        log.info("Incident {} closure approved by manager: {}", id, securityUtils.getCurrentUser().getEmail());

        User actor = securityUtils.getCurrentUser();
        String auditMessage = "Closure approved";
        if (StringUtils.hasText(request.getComments())) {
            auditMessage += ": " + request.getComments();
        }
        auditLogService.logAction("INCIDENT", incident.getId(), "CLOSURE_APPROVED",
                actor.getEmail(), actor.getName(), auditMessage);

        Incident saved = incidentRepository.save(incident);

        // Notify incident reporter
        notificationService.createInAppNotification(
                incident.getReportedBy().getId(),
                "Incident Closure Approved",
                "Your incident #" + incident.getReferenceId() + " '" + incident.getTitle() + "' has been approved for closure.",
                "INCIDENT_APPROVED",
                "/incidents/" + incident.getId()
        );

            // Also notify the safety officer who oversees closures
            var safetyOfficer = userRepository.findByRoleName("ROLE_SAFETY_OFFICER").stream().findFirst().orElse(null);
            if (safetyOfficer != null) {
                notificationService.createInAppNotification(
                    safetyOfficer.getId(),
                    "Incident Closure Approved",
                    "Incident #" + incident.getReferenceId() + " ('" + incident.getTitle() + "') was approved for closure.",
                    "INCIDENT_CLOSURE_APPROVED",
                    "/incidents/" + incident.getId()
                );
                notificationService.sendEmailNotification(
                    safetyOfficer.getEmail(),
                    "Incident Closure Approved: " + incident.getReferenceId(),
                    "Incident #" + incident.getReferenceId() + " ('" + incident.getTitle() + "') was approved for closure by " + actor.getName() + "."
                );
            }

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public IncidentResponse rejectClosure(Long id, RejectClosureRequest request) {
        // Only MANAGER can reject closure
        if (!securityUtils.isManager()) {
            throw new BadRequestException("Only Managers can reject incident closure.");
        }

        Incident incident = findById(id);

        // Verify incident is in PENDING_CLOSURE status
        if (!incident.getStatus().equals(IncidentStatus.PENDING_CLOSURE)) {
            throw new BadRequestException("Incident must be in PENDING_CLOSURE status to reject closure.");
        }

        // Reject closure: set status to REJECTED and store rejection reason
        incident.setStatus(IncidentStatus.REJECTED);
        incident.setClosureRejectionReason(request.getReason());

        log.info("Incident {} closure rejected by manager: {} - Reason: {}", 
            id, securityUtils.getCurrentUser().getEmail(), request.getReason());

        User actor = securityUtils.getCurrentUser();
        auditLogService.logAction("INCIDENT", incident.getId(), "CLOSURE_REJECTED",
                actor.getEmail(), actor.getName(),
                "Closure rejected. Reason: " + request.getReason());

        Incident saved = incidentRepository.save(incident);

        // Notify incident reporter
        notificationService.createInAppNotification(
                incident.getReportedBy().getId(),
                "Incident Closure Rejected",
                "Your incident #" + incident.getReferenceId() + " '" + incident.getTitle() + "' closure was rejected. Reason: " + request.getReason(),
                "INCIDENT_REJECTED",
                "/incidents/" + incident.getId()
        );

        return mapToResponse(saved);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Incident findById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", "id", id));
    }

    private void assertOwnerOrPrivileged(Incident incident) {
        User currentUser = securityUtils.getCurrentUser();
        boolean isOwner = incident.getReportedBy().getId().equals(currentUser.getId());
        boolean isAssignedInvestigator = incident.getAssignedTo() != null && incident.getAssignedTo().getId().equals(currentUser.getId());
        if (!isOwner && !isAssignedInvestigator && !securityUtils.isAdmin() && !securityUtils.isSafetyOfficer() && !securityUtils.isManager()) {
            throw new BadRequestException("You are not authorised to modify this incident.");
        }
    }

    private void validateStatusTransition(String currentStatus, String nextStatus) {
        if (currentStatus.equals(nextStatus)) {
            return;
        }
        String transitionKey = currentStatus + ">" + nextStatus;
        if (!ALLOWED_STATUS_TRANSITIONS.contains(transitionKey)) {
            throw new BadRequestException("Invalid status transition from " + currentStatus + " to " + nextStatus + ".");
        }
    }

    private IncidentResponse mapToResponse(Incident incident) {
        List<AttachmentResponse> attachments = incident.getAttachments().stream()
                .map(a -> AttachmentResponse.builder()
                        .id(a.getId())
                        .fileName(a.getFileName())
                        .fileType(a.getFileType())
                        .fileSize(a.getFileSize())
                        .fileUrl("/attachments/" + a.getId() + "/download")
                        .incidentId(incident.getId())
                        .build())
                .toList();

        IncidentResponse.IncidentResponseBuilder builder = IncidentResponse.builder()
                .id(incident.getId())
                .referenceId(incident.getReferenceId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .category(incident.getCategory())
                .location(incident.getLocation())
                .incidentDateTime(incident.getIncidentDateTime())
                .immediateActionTaken(incident.getImmediateActionTaken())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .reportedDate(incident.getReportedDate())
                .reportedById(incident.getReportedBy().getId())
                .reportedByName(incident.getReportedBy().getName())
                .reportedByEmail(incident.getReportedBy().getEmail())
                .investigationDueDate(incident.getInvestigationDueDate())
                .rootCause(incident.getRootCause())
                .investigationNotes(incident.getInvestigationNotes())
                .closureRejectionReason(incident.getClosureRejectionReason())
                .attachments(attachments);
        
        if (incident.getAssignedTo() != null) {
            builder.assignedToId(incident.getAssignedTo().getId())
                   .assignedToName(incident.getAssignedTo().getName());
        }
        
        return builder.build();
    }

    private String resolveSortProperty(String sortBy) {
        if (!StringUtils.hasText(sortBy)) {
            return "reportedDate";
        }

        return switch (sortBy.trim().toLowerCase()) {
            case "severity" -> "severity";
            case "date", "reporteddate" -> "reportedDate";
            default -> "reportedDate";
        };
    }
}
