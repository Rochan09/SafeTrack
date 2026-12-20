package com.safetrack.service;

import com.safetrack.dto.request.AssignIncidentRequest;
import com.safetrack.dto.request.ChangeStatusRequest;
import com.safetrack.dto.request.CreateIncidentRequest;
import com.safetrack.dto.request.IncidentFilterRequest;
import com.safetrack.dto.request.UpdateIncidentRequest;
import com.safetrack.dto.request.ApproveClosureRequest;
import com.safetrack.dto.request.RejectClosureRequest;
import com.safetrack.dto.response.IncidentResponse;
import com.safetrack.dto.response.PaginatedResponse;

import java.util.List;

public interface IncidentService {

    IncidentResponse createIncident(CreateIncidentRequest request);

    IncidentResponse getIncidentById(Long id);

    List<IncidentResponse> getAllIncidents();

    PaginatedResponse<IncidentResponse> getIncidentsWithFilters(IncidentFilterRequest filterRequest);

    List<IncidentResponse> getIncidentsByCurrentUser();

    /**
     * Get all investigations assigned to the currently logged-in user (for investigators)
     */
    List<IncidentResponse> getMyAssignedInvestigations();

    /**
     * Retrieve incidents matching filters for export (no pagination)
     */
    List<IncidentResponse> getIncidentsForExport(IncidentFilterRequest filterRequest);

    IncidentResponse updateIncident(Long id, UpdateIncidentRequest request);

    IncidentResponse changeIncidentStatus(Long id, ChangeStatusRequest request);

    IncidentResponse assignIncident(Long id, AssignIncidentRequest request);

    IncidentResponse approveClosure(Long id, ApproveClosureRequest request);

    IncidentResponse rejectClosure(Long id, RejectClosureRequest request);

    void deleteIncident(Long id);
}
