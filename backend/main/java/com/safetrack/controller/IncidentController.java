package com.safetrack.controller;

import com.safetrack.dto.request.AssignIncidentRequest;
import com.safetrack.dto.request.ChangeStatusRequest;
import com.safetrack.dto.request.CreateIncidentRequest;
import com.safetrack.dto.request.IncidentFilterRequest;
import com.safetrack.dto.request.UpdateIncidentRequest;
import com.safetrack.dto.request.ApproveClosureRequest;
import com.safetrack.dto.request.RejectClosureRequest;
import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.IncidentResponse;
import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.SeverityLevel;
import com.safetrack.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/incidents")
@RequiredArgsConstructor
@Tag(name = "Incidents", description = "Incident reporting and management")
@SecurityRequirement(name = "BearerAuth")
public class IncidentController {

    private final IncidentService incidentService;

    // ──────────────────────────────────────────────────────────────────────────
    // POST /incidents
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
        summary = "Report a new incident",
        description = "Any authenticated user can report an incident. Status defaults to OPEN."
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> createIncident(
            @Valid @RequestBody CreateIncidentRequest request) {

        IncidentResponse incident = incidentService.createIncident(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Incident reported successfully", incident));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /incidents
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(
        summary = "Get all incidents",
        description = "Admins and Safety Officers see all incidents; Employees see only their own."
    )
    public ResponseEntity<ApiResponse<List<IncidentResponse>>> getAllIncidents() {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getAllIncidents()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /incidents/search
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/search")
    @Operation(
        summary = "Search and filter incidents with pagination",
        description = "Search incidents by keyword, location, category/type, status, severity, and date range with pagination and sorting support."
    )
    public ResponseEntity<ApiResponse<?>> searchIncidents(
            @Parameter(description = "Search term (filters title, description, location)")
            @RequestParam(required = false) String searchTerm,

            @Parameter(description = "Filter by location/site")
            @RequestParam(required = false) String location,

            @Parameter(description = "Filter by category")
            @RequestParam(required = false) String category,

            @Parameter(description = "Filter by type (alias of category in the current schema)")
            @RequestParam(required = false) String type,
            
            @Parameter(description = "Filter by incident status")
            @RequestParam(required = false) String status,
            
            @Parameter(description = "Filter by severity level")
            @RequestParam(required = false) String severity,

            @Parameter(description = "Reported date from (ISO date, inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,

            @Parameter(description = "Reported date to (ISO date, inclusive)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,

            @Parameter(description = "Sort field: date or severity")
            @RequestParam(defaultValue = "date") String sortBy,

            @Parameter(description = "Sort direction: ASC or DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection,
            
            @Parameter(description = "Page number (0-indexed)")
            @RequestParam(defaultValue = "0") Integer page,
            
            @Parameter(description = "Records per page (max 100)")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        IncidentFilterRequest filterRequest = new IncidentFilterRequest();
        filterRequest.setSearchTerm(searchTerm);
        filterRequest.setLocation(location);
        filterRequest.setCategory(category);
        filterRequest.setType(type);
        filterRequest.setDateFrom(dateFrom);
        filterRequest.setDateTo(dateTo);
        filterRequest.setSortBy(sortBy);
        filterRequest.setSortDirection(sortDirection);
        filterRequest.setPage(page);
        filterRequest.setPageSize(pageSize);
        
        if (status != null) {
            try {
                filterRequest.setStatus(IncidentStatus.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid status value: " + status));
            }
        }
        
        if (severity != null) {
            try {
                filterRequest.setSeverity(SeverityLevel.valueOf(severity.toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid severity value: " + severity));
            }
        }
        
        var result = incidentService.getIncidentsWithFilters(filterRequest);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /incidents/my
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/my")
    @Operation(summary = "Get incidents reported by the currently logged-in user")
    public ResponseEntity<ApiResponse<List<IncidentResponse>>> getMyIncidents() {
        return ResponseEntity.ok(
                ApiResponse.success(incidentService.getIncidentsByCurrentUser()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /incidents/assigned/to-me
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/assigned/to-me")
    @Operation(
        summary = "Get investigations assigned to me (for investigators)",
        description = "Returns all incidents where the current user is assigned as the investigator."
    )
    public ResponseEntity<ApiResponse<List<IncidentResponse>>> getMyAssignedInvestigations() {
        return ResponseEntity.ok(
                ApiResponse.success(incidentService.getMyAssignedInvestigations()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /incidents/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get incident by ID")
    public ResponseEntity<ApiResponse<IncidentResponse>> getIncidentById(
            @Parameter(description = "Incident ID") @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(incidentService.getIncidentById(id)));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // PUT /incidents/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(
        summary = "Update incident details",
        description = "Owner, Safety Officer, or Admin can update. All fields are optional."
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> updateIncident(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentRequest request) {

        IncidentResponse updated = incidentService.updateIncident(id, request);
        return ResponseEntity.ok(ApiResponse.success("Incident updated successfully", updated));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // PATCH /incidents/{id}/status
    // ──────────────────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER', 'EMPLOYEE')")
    @Operation(
        summary = "Change incident status (ADMIN, SAFETY_OFFICER, MANAGER only)",
        description = "Allowed statuses: NEW | TRIAGED | INVESTIGATING | ACTIONS_IN_PROGRESS | PENDING_CLOSURE | CLOSED | REJECTED"
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest request) {

        IncidentResponse updated = incidentService.changeIncidentStatus(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Incident status changed to " + request.getStatus(), updated));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /incidents/{id}/assign
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(
        summary = "Assign incident to an investigator (ADMIN, SAFETY_OFFICER, MANAGER only)",
        description = "Assign an incident to a specific user for investigation."
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> assignIncident(
            @PathVariable Long id,
            @Valid @RequestBody AssignIncidentRequest request) {

        IncidentResponse updated = incidentService.assignIncident(id, request);
        return ResponseEntity.ok(ApiResponse.success("Incident assigned successfully", updated));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // DELETE /incidents/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete an incident",
        description = "Owner can delete their own incident; Admin can delete any incident."
    )
    public ResponseEntity<ApiResponse<Void>> deleteIncident(@PathVariable Long id) {
        incidentService.deleteIncident(id);
        return ResponseEntity.ok(ApiResponse.success("Incident deleted successfully", null));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /incidents/{id}/approve-closure (Manager only)
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/{id}/approve-closure")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Approve incident closure",
        description = "Only Managers can approve closure. Incident must be in PENDING_CLOSURE status and all corrective actions must be COMPLETED."
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> approveClosure(
            @PathVariable Long id,
            @Valid @RequestBody ApproveClosureRequest request) {
        IncidentResponse updated = incidentService.approveClosure(id, request);
        return ResponseEntity.ok(ApiResponse.success("Incident closure approved successfully", updated));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /incidents/{id}/reject-closure (Manager only)
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/{id}/reject-closure")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Reject incident closure",
        description = "Only Managers can reject closure. Incident must be in PENDING_CLOSURE status."
    )
    public ResponseEntity<ApiResponse<IncidentResponse>> rejectClosure(
            @PathVariable Long id,
            @Valid @RequestBody RejectClosureRequest request) {
        IncidentResponse updated = incidentService.rejectClosure(id, request);
        return ResponseEntity.ok(ApiResponse.success("Incident closure rejected successfully", updated));
    }
}
