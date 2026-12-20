package com.safetrack.dto.request;

import com.safetrack.entity.CorrectiveActionStatus;
import lombok.Data;

@Data
public class UpdateCorrectiveActionRequest {

    private CorrectiveActionStatus status;

    private String progressNotes;
}
