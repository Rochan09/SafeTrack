package com.safetrack.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClosureApprovalRequest {

    @NotNull(message = "Approve/reject decision is required")
    private Boolean approve;

    private String reason;
}
