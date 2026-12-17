
package com.lifequest.mission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitProofRequest(

        @NotBlank
        @Size(max = 1000)
        String proofText,

        @Size(max = 500)
        String proofUrl

) {}
