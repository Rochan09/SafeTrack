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
public class SeverityStatsResponse {

    private long totalIncidents;
    private Map<String, Long> countBySeverity;
    private Map<String, Double> percentageBySeverity;
}
