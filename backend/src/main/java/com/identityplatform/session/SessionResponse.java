package com.identityplatform.session;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        Instant createdAt,
        Instant lastActivityAt,
        Instant expiresAt,
        boolean current
) {
}