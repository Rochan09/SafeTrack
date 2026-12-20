package com.safetrack.controller;

import com.safetrack.dto.response.ApiResponse;
import com.safetrack.dto.response.IncidentSummaryResponse;
import com.safetrack.dto.response.SeverityStatsResponse;
import com.safetrack.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SAFETY_OFFICER')")
@Tag(name = "Reports", description = "Analytics and statistics — Admin & Safety Officer only")
@SecurityRequirement(name = "BearerAuth")
public class ReportController {

    private final ReportService reportService;

    // ──────────────────────────────────────────────────────────────────────────
    // GET /reports/summary
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/summary")
    @Operation(
        summary = "Incident summary report",
        description = "Returns total incidents, counts per status, total observations and total users."
    )
    public ResponseEntity<ApiResponse<IncidentSummaryResponse>> getIncidentSummary() {
        return ResponseEntity.ok(
                ApiResponse.success("Incident summary report", reportService.getIncidentSummary()));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /reports/severity-stats
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/severity-stats")
    @Operation(
        summary = "Severity statistics",
        description = "Returns incident counts and percentage distribution by severity level."
    )
    public ResponseEntity<ApiResponse<SeverityStatsResponse>> getSeverityStats() {
        return ResponseEntity.ok(
                ApiResponse.success("Severity statistics", reportService.getSeverityStatistics()));
    }

    @GetMapping("/grouped")
    @Operation(summary = "Grouped analytics by location or category", description = "Returns grouped counts (total/open/closed) and severity breakdown for each group")
    public ResponseEntity<ApiResponse<java.util.List<com.safetrack.dto.response.GroupedStatsResponse>>> getGrouped(
            @org.springframework.web.bind.annotation.RequestParam String groupBy,
            @org.springframework.web.bind.annotation.RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate dateFrom,
            @org.springframework.web.bind.annotation.RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate dateTo
    ) {
        return ResponseEntity.ok(ApiResponse.success("Grouped stats", reportService.getGroupedStats(groupBy, dateFrom, dateTo)));
    }
}
