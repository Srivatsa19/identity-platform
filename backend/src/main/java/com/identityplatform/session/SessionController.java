package com.identityplatform.session;

import com.identityplatform.security.IdentityPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final CsrfTokenRepository csrfTokenRepository;

    public SessionController(SessionService sessionService, CsrfTokenRepository csrfTokenRepository) {
        this.sessionService = sessionService;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @GetMapping
    public List<SessionResponse> getSessions(@AuthenticationPrincipal IdentityPrincipal principal) {
        return sessionService.getActiveSessions(principal.userId(), principal.sessionId());
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeSession(@PathVariable UUID sessionId, @AuthenticationPrincipal IdentityPrincipal principal, HttpServletResponse response, HttpServletRequest request) {
        boolean revoked = sessionService.revokeUserSession(sessionId, principal.userId());
        if (!revoked) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
        }
        if (sessionId.equals(principal.sessionId())) {
            ResponseCookie cookie = ResponseCookie
                    .from("SESSION", "")
                    .httpOnly(true)
                    .secure(false) // Local HTTP development only
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(Duration.ZERO)
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            csrfTokenRepository.saveToken(null, request, response);
        }
    }
}