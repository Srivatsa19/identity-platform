package com.identityplatform.session;

import com.identityplatform.authentication.SecurityContext;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public List<SessionResponse> getSessions(@RequestAttribute(SecurityContext.ATTRIBUTE_NAME) SecurityContext securityContext) {
        if (!securityContext.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return sessionService.getActiveSessions(securityContext.getUser().getId(), securityContext.getSessionId());
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeSession(@PathVariable UUID sessionId, @RequestAttribute(SecurityContext.ATTRIBUTE_NAME) SecurityContext securityContext, HttpServletResponse response) {
        if (!securityContext.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        boolean revoked = sessionService.revokeUserSession(sessionId, securityContext.getUser().getId());
        if (!revoked) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found");
        }
        if (sessionId.equals(securityContext.getSessionId())) {
            ResponseCookie cookie = ResponseCookie
                    .from("SESSION", "")
                    .httpOnly(true)
                    .secure(false) // Local HTTP development only
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(Duration.ZERO)
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }
    }
}