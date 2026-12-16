
package com.lifequest.goal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGoalRequest(
        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        String category,

        @Size(max = 500)
        String targetDescription
) {}
