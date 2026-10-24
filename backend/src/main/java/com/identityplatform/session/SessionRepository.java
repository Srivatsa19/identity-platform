package com.identityplatform.session;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {

    @EntityGraph(attributePaths = "user")
    Optional<Session> findByTokenHashAndRevokedAtIsNull(String tokenHash);

    @Modifying
    @Query("""
    UPDATE Session s
    SET s.lastActivityAt = :now
    WHERE s.id = :sessionId
      AND s.lastActivityAt <= :threshold
      AND s.expiresAt > :now
      AND s.revokedAt IS NULL
      AND s.lastActivityAt > :idleCutoff
    """)
    int updateLastActivityIfNeeded(
            @Param("sessionId") UUID sessionId,
            @Param("now") Instant now,
            @Param("threshold") Instant threshold,
            @Param("idleCutoff") Instant idleCutoff
    );

    List<Session> findByUser_IdAndRevokedAtIsNull(UUID userId);

    Optional<Session> findByIdAndUser_IdAndRevokedAtIsNull(UUID sessionId, UUID userId);

}