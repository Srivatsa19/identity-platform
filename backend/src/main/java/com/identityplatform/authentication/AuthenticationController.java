package com.identityplatform.authentication;

import com.identityplatform.session.CreatedSession;
import com.identityplatform.session.SessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import org.springframework.http.HttpHeaders;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final SessionService sessionService;
    private final CsrfTokenRepository csrfTokenRepository;

    public AuthenticationController(AuthenticationService authenticationService, SessionService sessionService, CsrfTokenRepository csrfTokenRepository) {
        this.authenticationService = authenticationService;
        this.sessionService = sessionService;
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @PostMapping("/login")
    public void login(@Valid @RequestBody LoginRequest request, @CookieValue(name = "SESSION", required = false) String existingToken, HttpServletResponse response, HttpServletRequest httpRequest) {
        CreatedSession createdSession = authenticationService.authenticate(request.email(), request.password(), existingToken);
        ResponseCookie cookie = ResponseCookie
                .from("SESSION", createdSession.rawToken())
                .httpOnly(true)
                .secure(false) // Local HTTP development only
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        csrfTokenRepository.saveToken(null, httpRequest, response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@CookieValue(name = "SESSION", required = false) String rawToken, HttpServletResponse response, HttpServletRequest request) {
        if (rawToken != null) {
            sessionService.revokeSession(rawToken);
        }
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