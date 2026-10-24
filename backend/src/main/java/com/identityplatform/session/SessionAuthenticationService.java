package com.identityplatform.session;

import com.identityplatform.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class SessionAuthenticationService {

    private final SessionRepository sessionRepository;
    private final SessionTokenHasher tokenHasher;

    private static final Duration ACTIVITY_UPDATE_INTERVAL = Duration.ofMinutes(5);
    private static final Duration IDLE_TIMEOUT = Duration.ofMinutes(30);

    public SessionAuthenticationService(SessionRepository sessionRepository, SessionTokenHasher tokenHasher) {
        this.sessionRepository = sessionRepository;
        this.tokenHasher = tokenHasher;
    }

    @Transactional
    public AuthenticatedSession authenticate(String rawToken) {
        String tokenHash = tokenHasher.hash(rawToken);
        Session session = sessionRepository.findByTokenHashAndRevokedAtIsNull(tokenHash).orElseThrow(() ->new IllegalArgumentException("Invalid session"));
        Instant now = Instant.now();
        if (!now.isBefore(session.getExpiresAt()) || !now.isBefore(session.getLastActivityAt().plus(IDLE_TIMEOUT))) {
            throw new IllegalArgumentException("Invalid session");
        }
        Instant threshold = now.minus(ACTIVITY_UPDATE_INTERVAL);
        Instant idleCutoff = now.minus(IDLE_TIMEOUT);
        if (!session.getLastActivityAt().isAfter(threshold)) {
            sessionRepository.updateLastActivityIfNeeded(session.getId(), now, threshold, idleCutoff);
        }
        return new AuthenticatedSession(session.getId(), session.getUser());
    }

}