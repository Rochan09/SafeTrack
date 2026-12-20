package com.safetrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateObservationRequest {

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Hazard category is required")
    @Size(max = 100)
    private String hazardCategory;

    private String suggestedImprovement;

    @NotBlank(message = "Location is required")
    @Size(max = 200, message = "Location must not exceed 200 characters")
    private String location;

    @NotNull(message = "Observation date/time is required")
    private LocalDateTime observationDateTime;
}
