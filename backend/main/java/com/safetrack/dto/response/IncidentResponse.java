package com.safetrack.dto.response;

import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.SeverityLevel;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class IncidentResponse {

    private Long id;
    private String referenceId;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime incidentDateTime;
    private String immediateActionTaken;
    private SeverityLevel severity;
    private IncidentStatus status;
    private LocalDateTime reportedDate;

    private Long reportedById;
    private String reportedByName;
    private String reportedByEmail;

    private Long assignedToId;
    private String assignedToName;
    private LocalDateTime investigationDueDate;

    private String rootCause;
    private String investigationNotes;
    private String closureRejectionReason;

    private List<AttachmentResponse> attachments;
    private List<CorrectiveActionResponse> correctiveActions;
}
