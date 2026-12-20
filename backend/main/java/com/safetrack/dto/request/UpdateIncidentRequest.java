package com.safetrack.dto.request;

import com.safetrack.entity.SeverityLevel;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateIncidentRequest {

    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    @Size(max = 100)
    private String category;

    @Size(max = 200, message = "Location must not exceed 200 characters")
    private String location;

    @PastOrPresent(message = "Incident date/time must be in the past or present")
    private LocalDateTime incidentDateTime;

    private String immediateActionTaken;

    private SeverityLevel severity;

    private String rootCause;

    private String investigationNotes;
}
