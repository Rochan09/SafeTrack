package com.safetrack.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ObservationResponse {

    private Long id;
    private String referenceId;
    private String description;
    private String hazardCategory;
    private String suggestedImprovement;
    private String location;
    private LocalDateTime observationDateTime;
    private String status;
    private LocalDateTime reportedDate;
    private Long reportedById;
    private String reportedByName;
    private String reportedByEmail;
}
