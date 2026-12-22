package com.lifequest.mission.dto;

import jakarta.validation.constraints.*;

public record SubmitProofRequest(
        @Size(max = 1000) String proofText,
        @Size(max = 500)
        @Pattern(regexp = "(?i)^https?://[^\\s/]+(?:/[^\\s]*)?$") String proofUrl,
        @Size(max = 255) String fileName,
        @Size(max = 100) String fileType,
        @Size(max = 6990508) String fileBase64
) {
    @AssertTrue(message = "Add proof text, a link, or a file")
    public boolean isProofProvided() {
        return present(proofText) || present(proofUrl) || present(fileBase64);
    }

    @AssertTrue(message = "File name, type and content are required together")
    public boolean isFileComplete() {
        return (!present(fileName) && !present(fileType) && !present(fileBase64))
                || (present(fileName) && present(fileType) && present(fileBase64));
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
