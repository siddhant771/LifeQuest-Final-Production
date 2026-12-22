package com.lifequest.assessment.dto;

import jakarta.validation.constraints.*;

public record AssessmentRequest(
        @NotBlank @Size(max = 500) String goalOutcome,
        @NotNull @Min(1) @Max(365) Integer availableDays
) {}
