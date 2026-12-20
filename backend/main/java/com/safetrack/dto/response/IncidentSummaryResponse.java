package com.safetrack.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentSummaryResponse {

    private long totalIncidents;
    private long openIncidents;
    private long resolvedIncidents;
    private long closedIncidents;
    private long underReviewIncidents;
    private long inProgressIncidents;
    private long rejectedIncidents;
    private long totalObservations;
    private long totalUsers;
    private Map<String, Long> incidentsByStatus;
    private Map<String, Long> incidentsBySeverity;
}
