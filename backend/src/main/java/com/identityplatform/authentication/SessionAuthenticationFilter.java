package com.identityplatform.authentication;

import com.identityplatform.security.IdentityPrincipal;
import com.identityplatform.session.AuthenticatedSession;
import com.identityplatform.session.SessionAuthenticationService;
import com.identityplatform.user.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

@Component
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private static final String SESSION_COOKIE = "SESSION";

    private final SessionAuthenticationService sessionAuthenticationService;

    public SessionAuthenticationFilter(SessionAuthenticationService sessionAuthenticationService) {
        this.sessionAuthenticationService = sessionAuthenticationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        findSessionCookie(request)
                .map(Cookie::getValue)
                .ifPresent(this::authenticate);
        filterChain.doFilter(request, response);
    }

    private void authenticate(String rawToken) {
        try {

            AuthenticatedSession authenticatedSession = sessionAuthenticationService.authenticate(rawToken);

            IdentityPrincipal principal = new IdentityPrincipal(authenticatedSession.user().getId(), authenticatedSession.user().getEmail(), authenticatedSession.sessionId());
            Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
            org.springframework.security.core.context.SecurityContext springContext = SecurityContextHolder.createEmptyContext();
            springContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(springContext);

        } catch (IllegalArgumentException ignored) {
            // Invalid session means anonymous request for now.
        }
    }

    private Optional<Cookie> findSessionCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies).filter(cookie -> SESSION_COOKIE.equals(cookie.getName())).findFirst();
    }
}