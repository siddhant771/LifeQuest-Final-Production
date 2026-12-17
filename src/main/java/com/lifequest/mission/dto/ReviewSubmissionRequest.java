
package com.lifequest.mission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReviewSubmissionRequest(

        @NotBlank
        @Pattern(regexp = "APPROVED|REJECTED")
        String decision,

        @Size(max = 500)
        String reviewerNote

) {}
