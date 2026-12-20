package com.safetrack.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuditLogResponse {

    private Long id;
    private String entityType;
    private Long entityId;
    private String action;
    private String actorEmail;
    private String actorName;
    private String details;
    private LocalDateTime createdAt;
}
