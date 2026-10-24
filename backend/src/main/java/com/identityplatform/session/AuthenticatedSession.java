package com.identityplatform.session;

import com.identityplatform.user.User;
import java.util.UUID;

public record AuthenticatedSession(
        UUID sessionId,
        User user
) {
}