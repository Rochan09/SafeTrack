package com.safetrack.controller;

import com.safetrack.dto.request.CreateCorrectiveActionRequest;
import com.safetrack.dto.request.UpdateCorrectiveActionRequest;
import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.CorrectiveActionResponse;
import com.safetrack.service.CorrectiveActionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/corrective-actions")
@RequiredArgsConstructor
@Tag(name = "Corrective Actions", description = "Manage corrective actions for incidents")
@SecurityRequirement(name = "BearerAuth")
public class CorrectiveActionController {

    private final CorrectiveActionService correctiveActionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER', 'MANAGER', 'EMPLOYEE')")
    @Operation(summary = "Create corrective action", description = "Create a new corrective action for an incident")
    public ResponseEntity<ApiResponse<CorrectiveActionResponse>> createAction(
            @Valid @RequestBody CreateCorrectiveActionRequest request) {
        CorrectiveActionResponse response = correctiveActionService.createAction(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Corrective action created", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get corrective action by ID")
    public ResponseEntity<ApiResponse<CorrectiveActionResponse>> getActionById(
            @Parameter(description = "Corrective action ID") @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(correctiveActionService.getActionById(id)));
    }

    @GetMapping("/incident/{incidentId}")
    @Operation(summary = "Get all corrective actions for an incident")
    public ResponseEntity<ApiResponse<List<CorrectiveActionResponse>>> getActionsByIncident(
            @Parameter(description = "Incident ID") @PathVariable Long incidentId) {
        return ResponseEntity.ok(
                ApiResponse.success(correctiveActionService.getActionsByIncident(incidentId)));
    }

    @GetMapping("/my-actions")
    @Operation(summary = "Get corrective actions assigned to me")
    public ResponseEntity<ApiResponse<List<CorrectiveActionResponse>>> getMyActions() {
        return ResponseEntity.ok(ApiResponse.success(correctiveActionService.getMyActions()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update corrective action")
    public ResponseEntity<ApiResponse<CorrectiveActionResponse>> updateAction(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCorrectiveActionRequest request) {
        CorrectiveActionResponse response = correctiveActionService.updateAction(id, request);
        return ResponseEntity.ok(ApiResponse.success("Corrective action updated", response));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Mark corrective action as completed")
    public ResponseEntity<ApiResponse<CorrectiveActionResponse>> completeAction(
            @PathVariable Long id) {
        CorrectiveActionResponse response = correctiveActionService.completeAction(id);
        return ResponseEntity.ok(ApiResponse.success("Corrective action marked as completed", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
    @Operation(summary = "Delete corrective action")
    public ResponseEntity<ApiResponse<Void>> deleteAction(@PathVariable Long id) {
        correctiveActionService.deleteAction(id);
        return ResponseEntity.ok(ApiResponse.success("Corrective action deleted", null));
    }
}
