
package com.lifequest.profile.dto;

import java.util.UUID;

public record ProfileResponse(
        UUID userId,
        String name,
        String email,
        String bio
) {}
