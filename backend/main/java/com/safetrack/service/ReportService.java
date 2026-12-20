package com.safetrack.service;

import com.safetrack.dto.response.IncidentSummaryResponse;
import com.safetrack.dto.response.SeverityStatsResponse;

public interface ReportService {

    /**
     * High-level incident summary: totals per status + observations count + user count.
     */
    IncidentSummaryResponse getIncidentSummary();

    /**
     * Breakdown of incidents by severity level with percentage calculations.
     */
    SeverityStatsResponse getSeverityStatistics();

    /**
     * Grouped analytics by `location` or `category` with optional date range.
     */
    java.util.List<com.safetrack.dto.response.GroupedStatsResponse> getGroupedStats(String groupBy, java.time.LocalDate dateFrom, java.time.LocalDate dateTo);
}
