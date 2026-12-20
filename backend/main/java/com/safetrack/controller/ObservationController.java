package com.safetrack.controller;

import com.safetrack.dto.request.CreateObservationRequest;
import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.ObservationResponse;
import com.safetrack.service.ObservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/observations")
@RequiredArgsConstructor
@Tag(name = "Observations", description = "Safety observation reporting")
@SecurityRequirement(name = "BearerAuth")
public class ObservationController {

    private final ObservationService observationService;

    // ──────────────────────────────────────────────────────────────────────────
    // POST /observations
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
        summary = "Submit a new safety observation",
        description = "Any authenticated user can submit an observation."
    )
    public ResponseEntity<ApiResponse<ObservationResponse>> createObservation(
            @Valid @RequestBody CreateObservationRequest request) {

        ObservationResponse response = observationService.createObservation(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Observation submitted successfully", response));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /observations
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(
        summary = "Get all observations",
        description = "Admins and Safety Officers see all; Employees see only their own."
    )
    public ResponseEntity<ApiResponse<List<ObservationResponse>>> getAllObservations() {
        return ResponseEntity.ok(ApiResponse.success(observationService.getAllObservations()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /observations/my
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/my")
    @Operation(summary = "Get observations submitted by the current user")
    public ResponseEntity<ApiResponse<List<ObservationResponse>>> getMyObservations() {
        return ResponseEntity.ok(
                ApiResponse.success(observationService.getObservationsByCurrentUser()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /observations/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get observation by ID")
    public ResponseEntity<ApiResponse<ObservationResponse>> getObservationById(
            @Parameter(description = "Observation ID") @PathVariable Long id) {

        return ResponseEntity.ok(ApiResponse.success(observationService.getObservationById(id)));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // DELETE /observations/{id}
    // ──────────────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete an observation",
        description = "Owner can delete their own observation; Admin can delete any."
    )
    public ResponseEntity<ApiResponse<Void>> deleteObservation(@PathVariable Long id) {
        observationService.deleteObservation(id);
        return ResponseEntity.ok(ApiResponse.success("Observation deleted successfully", null));
    }
}
