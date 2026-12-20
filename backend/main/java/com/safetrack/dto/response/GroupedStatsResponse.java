package com.safetrack.dto.response;

import lombok.*;

import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GroupedStatsResponse {
    private String groupKey; // location or category
    private long total;
    private long openCount;
    private long closedCount;
    private Map<String, Long> severityCounts; // severity -> count
}
