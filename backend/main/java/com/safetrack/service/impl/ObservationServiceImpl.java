package com.safetrack.service.impl;

import com.safetrack.dto.request.CreateObservationRequest;
import com.safetrack.dto.response.ObservationResponse;
import com.safetrack.entity.Observation;
import com.safetrack.entity.User;
import com.safetrack.exception.BadRequestException;
import com.safetrack.exception.ResourceNotFoundException;
import com.safetrack.repository.ObservationRepository;
import com.safetrack.service.AuditLogService;
import com.safetrack.service.ObservationService;
import com.safetrack.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final SecurityUtils securityUtils;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public ObservationResponse createObservation(CreateObservationRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        log.info("Creating observation by: {}", currentUser.getEmail());

        Observation observation = Observation.builder()
                .referenceId(null)
                .description(request.getDescription())
                .hazardCategory(request.getHazardCategory())
                .suggestedImprovement(request.getSuggestedImprovement())
                .location(request.getLocation())
                .observationDateTime(request.getObservationDateTime())
                .reportedBy(currentUser)
                .build();

        Observation saved = observationRepository.save(observation);
        if (saved.getReferenceId() == null || saved.getReferenceId().isBlank()) {
            saved.setReferenceId(String.format("OBS-%04d", saved.getId()));
            saved = observationRepository.save(saved);
        }

        auditLogService.logAction("OBSERVATION", saved.getId(), "CREATED",
            currentUser.getEmail(), currentUser.getName(),
            "Observation created: " + saved.getReferenceId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ObservationResponse getObservationById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObservationResponse> getAllObservations() {
        if (securityUtils.isAdmin() || securityUtils.isSafetyOfficer()) {
            return observationRepository.findAllOrderByReportedDateDesc()
                    .stream().map(this::mapToResponse).toList();
        }
        return getObservationsByCurrentUser();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObservationResponse> getObservationsByCurrentUser() {
        User currentUser = securityUtils.getCurrentUser();
        return observationRepository.findByReportedById(currentUser.getId())
                .stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional
    public void deleteObservation(Long id) {
        Observation observation = findById(id);
        User currentUser = securityUtils.getCurrentUser();

        boolean isOwner = observation.getReportedBy().getId().equals(currentUser.getId());
        if (!isOwner && !securityUtils.isAdmin()) {
            throw new BadRequestException("You are not authorised to delete this observation.");
        }

        auditLogService.logAction("OBSERVATION", observation.getId(), "DELETED",
                currentUser.getEmail(), currentUser.getName(),
                "Observation deleted: " + observation.getReferenceId());

        log.info("Deleting observation id: {}", id);
        observationRepository.delete(observation);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Observation findById(Long id) {
        return observationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", "id", id));
    }

    private ObservationResponse mapToResponse(Observation obs) {
        return ObservationResponse.builder()
                .id(obs.getId())
                .referenceId(obs.getReferenceId())
                .description(obs.getDescription())
                .hazardCategory(obs.getHazardCategory())
                .suggestedImprovement(obs.getSuggestedImprovement())
                .location(obs.getLocation())
                .observationDateTime(obs.getObservationDateTime())
                .status(obs.getStatus())
                .reportedDate(obs.getReportedDate())
                .reportedById(obs.getReportedBy().getId())
                .reportedByName(obs.getReportedBy().getName())
                .reportedByEmail(obs.getReportedBy().getEmail())
                .build();
    }
}
