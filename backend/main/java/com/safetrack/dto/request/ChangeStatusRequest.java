package com.safetrack.dto.request;

import com.safetrack.entity.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStatusRequest {

    @NotNull(message = "Status is required")
    private IncidentStatus status;

    private String comment;
}
