package com.identityplatform.security;

import java.util.UUID;

public record IdentityPrincipal(
        UUID userId,
        String email,
        UUID sessionId
) {
}