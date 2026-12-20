package com.safetrack.service.impl;

import com.safetrack.dto.request.CreateCorrectiveActionRequest;
import com.safetrack.dto.request.UpdateCorrectiveActionRequest;
import com.safetrack.dto.response.CorrectiveActionResponse;
import com.safetrack.entity.CorrectiveAction;
import com.safetrack.entity.CorrectiveActionStatus;
import com.safetrack.entity.Incident;
import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.User;
import com.safetrack.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import com.safetrack.repository.CorrectiveActionRepository;
import com.safetrack.repository.IncidentRepository;
import com.safetrack.repository.UserRepository;
import com.safetrack.service.AuditLogService;
import com.safetrack.service.CorrectiveActionService;
import com.safetrack.service.NotificationService;
import com.safetrack.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CorrectiveActionServiceImpl implements CorrectiveActionService {

    private final CorrectiveActionRepository correctiveActionRepository;
    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CorrectiveActionResponse createAction(CreateCorrectiveActionRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Incident incident = incidentRepository.findById(request.getIncidentId())
                .orElseThrow(() -> new ResourceNotFoundException("Incident", "id", request.getIncidentId()));

        User assignedUser = null;
        if (request.getAssignedUserId() != null) {
            assignedUser = userRepository.findById(request.getAssignedUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedUserId()));
        }

        CorrectiveAction action = CorrectiveAction.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .incident(incident)
                .assignedUser(assignedUser)
                .status(CorrectiveActionStatus.OPEN)
                .build();

        CorrectiveAction saved = correctiveActionRepository.save(action);
        log.info("Corrective action created: {} for incident: {}", saved.getId(), incident.getId());

        auditLogService.logAction("CORRECTIVE_ACTION", saved.getId(), "CREATED",
                currentUser.getEmail(), currentUser.getName(),
                "Action created: " + request.getTitle());

        // Send notification to assigned user if applicable
        if (assignedUser != null) {
            String dueDate = request.getDueDate() != null ? request.getDueDate().toString() : "Not specified";
            notificationService.notifyActionAssigned(assignedUser, request.getTitle(), 
                incident.getTitle(), dueDate);
        }

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CorrectiveActionResponse getActionById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getActionsByIncident(Long incidentId) {
        return correctiveActionRepository.findByIncidentId(incidentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getMyActions() {
        User currentUser = securityUtils.getCurrentUser();
        return correctiveActionRepository.findByAssignedUserId(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public CorrectiveActionResponse updateAction(Long id, UpdateCorrectiveActionRequest request) {
        CorrectiveAction action = findById(id);
        User currentUser = securityUtils.getCurrentUser();

        // Only the assigned action owner may update progress or status
        if (action.getAssignedUser() == null || !action.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Only the assigned action owner may update this corrective action.");
        }

        if (request.getProgressNotes() != null) {
            action.setProgressNotes(request.getProgressNotes());
        }
        if (request.getStatus() != null) {
            action.setStatus(request.getStatus());
        }

        CorrectiveAction saved = correctiveActionRepository.save(action);
        moveIncidentToPendingClosureIfReady(saved.getIncident(), currentUser);
        
        auditLogService.logAction("CORRECTIVE_ACTION", action.getId(), "UPDATED",
                currentUser.getEmail(), currentUser.getName(),
                "Action updated with progress notes");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public CorrectiveActionResponse completeAction(Long id) {
        CorrectiveAction action = findById(id);
        User currentUser = securityUtils.getCurrentUser();

        // Only the assigned action owner may mark the action as completed
        if (action.getAssignedUser() == null || !action.getAssignedUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Only the assigned action owner may complete this corrective action.");
        }

        action.setStatus(CorrectiveActionStatus.COMPLETED);
        action.setCompletedAt(LocalDateTime.now());

        CorrectiveAction saved = correctiveActionRepository.save(action);
        moveIncidentToPendingClosureIfReady(saved.getIncident(), currentUser);
        
        auditLogService.logAction("CORRECTIVE_ACTION", action.getId(), "COMPLETED",
                currentUser.getEmail(), currentUser.getName(),
                "Action marked as completed");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteAction(Long id) {
        CorrectiveAction action = findById(id);
        User currentUser = securityUtils.getCurrentUser();

        correctiveActionRepository.delete(action);
        log.info("Corrective action deleted: {}", id);

        auditLogService.logAction("CORRECTIVE_ACTION", id, "DELETED",
                currentUser.getEmail(), currentUser.getName(),
                "Action deleted");
    }

    private CorrectiveAction findById(Long id) {
        return correctiveActionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Corrective Action", "id", id));
    }

    private void moveIncidentToPendingClosureIfReady(Incident incident, User actor) {
        if (incident == null || incident.getStatus() != IncidentStatus.ACTIONS_IN_PROGRESS) {
            return;
        }

        long incompleteActions = correctiveActionRepository.countByIncidentIdAndStatusNot(incident.getId());
        if (incompleteActions > 0) {
            return;
        }

        incident.setStatus(IncidentStatus.PENDING_CLOSURE);
        incidentRepository.save(incident);

        auditLogService.logAction("INCIDENT", incident.getId(), "STATUS_CHANGED",
                actor.getEmail(), actor.getName(),
                "Status changed from ACTIONS_IN_PROGRESS to PENDING_CLOSURE (all corrective actions completed)");
    }

    private CorrectiveActionResponse mapToResponse(CorrectiveAction action) {
        return CorrectiveActionResponse.builder()
                .id(action.getId())
                .title(action.getTitle())
                .description(action.getDescription())
                .status(action.getStatus())
                .progressNotes(action.getProgressNotes())
                .dueDate(action.getDueDate())
                .completedAt(action.getCompletedAt())
                .createdAt(action.getCreatedAt())
                .incidentId(action.getIncident().getId())
                .assignedUserId(action.getAssignedUser() != null ? action.getAssignedUser().getId() : null)
                .assignedUserName(action.getAssignedUser() != null ? action.getAssignedUser().getName() : null)
                .build();
    }
}
