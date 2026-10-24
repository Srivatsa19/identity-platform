package com.identityplatform.session;

import com.identityplatform.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SessionService {

    private static final Duration SESSION_DURATION = Duration.ofDays(7);

    private final SessionRepository sessionRepository;
    private final SessionTokenGenerator tokenGenerator;
    private final SessionTokenHasher tokenHasher;

    public SessionService(SessionRepository sessionRepository, SessionTokenGenerator tokenGenerator, SessionTokenHasher tokenHasher) {
        this.sessionRepository = sessionRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenHasher = tokenHasher;
    }

    public CreatedSession createSession(User user) {
        String rawToken = tokenGenerator.generate();
        String tokenHash = tokenHasher.hash(rawToken);
        Instant expiresAt = Instant.now().plus(SESSION_DURATION);
        Session session = new Session(tokenHash, user, expiresAt);
        Session savedSession = sessionRepository.save(session);
        return new CreatedSession(savedSession, rawToken);
    }

    @Transactional
    public void revokeSession(String rawToken) {
        String tokenHash = tokenHasher.hash(rawToken);
        Optional<Session> session = sessionRepository.findByTokenHashAndRevokedAtIsNull(tokenHash);
        session.ifPresent(Session::revoke);
    }

    @Transactional
    public CreatedSession rotateSession(User authenticatedUser, String existingToken) {
        if (existingToken != null && !existingToken.isBlank()) {
            String existingTokenHash = tokenHasher.hash(existingToken);
            sessionRepository.findByTokenHashAndRevokedAtIsNull(existingTokenHash)
                    .ifPresent(existingSession -> {
                        boolean sameUser = existingSession.getUser().getId().equals(authenticatedUser.getId());
                        if (sameUser && !existingSession.isExpired()) {
                            existingSession.revoke();
                        }
                    });
        }
        return createSession(authenticatedUser);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getActiveSessions(UUID userId, UUID currentSessionId) {
        Instant now = Instant.now();
        return sessionRepository
                .findByUser_IdAndRevokedAtIsNull(userId)
                .stream()
                .filter(session -> now.isBefore(session.getExpiresAt()))
                .filter(session -> now.isBefore(session.getLastActivityAt().plus(Duration.ofMinutes(30))))
                .map(session -> new SessionResponse(
                        session.getId(),
                        session.getCreatedAt(),
                        session.getLastActivityAt(),
                        session.getExpiresAt(),
                        session.getId().equals(currentSessionId)
                ))
                .toList();
    }

    @Transactional
    public boolean revokeUserSession(UUID sessionId, UUID userId) {
        return sessionRepository
                .findByIdAndUser_IdAndRevokedAtIsNull(sessionId, userId)
                .map(session -> {
                    session.revoke();
                    return true;
                })
                .orElse(false);
    }

}