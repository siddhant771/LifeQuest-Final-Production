
package com.lifequest.identity.dto;

import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String name,
        String email,
        String token,
        String tokenType
) {}
