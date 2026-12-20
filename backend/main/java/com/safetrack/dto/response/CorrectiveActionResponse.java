package com.safetrack.dto.response;

import com.safetrack.entity.CorrectiveActionStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CorrectiveActionResponse {

    private Long id;
    private String title;
    private String description;
    private CorrectiveActionStatus status;
    private String progressNotes;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private Long incidentId;
    private String incidentTitle;
    private Long assignedUserId;
    private String assignedUserName;
}
