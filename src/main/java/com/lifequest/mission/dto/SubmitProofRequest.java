
package com.lifequest.mission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record SubmitProofRequest(

        @NotBlank
        @Size(max = 1000)
        String proofText,

        @Size(max = 500)
        @Pattern(regexp = "(?i)^https?://[^\\s/]+(?:/[^\\s]*)?$", message = "Enter a valid HTTP or HTTPS URL")
        String proofUrl

) {}
