package com.safetrack.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssignIncidentRequest {

    @NotNull(message = "Assigned user ID is required")
    private Long assignedToUserId;

    @NotNull(message = "Investigation due date is required")
    @FutureOrPresent(message = "Investigation due date must be today or in the future")
    private LocalDateTime investigationDueDate;
}
