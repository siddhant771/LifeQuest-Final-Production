
package com.lifequest.assessment.dto;

import jakarta.validation.constraints.*;

public record AssessmentRequest(

        @NotBlank
        @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED")
        String currentLevel,

        @NotNull
        @Min(15)
        @Max(600)
        Integer dailyMinutes

) {}
