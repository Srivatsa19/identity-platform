package com.identityplatform.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
public class RestAccessDeniedHandler
        implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public RestAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        SecurityErrorResponse error;
        if (accessDeniedException instanceof MissingCsrfTokenException) {
            error = new SecurityErrorResponse(
                    403,
                    "CSRF_TOKEN_MISSING",
                    "CSRF validation failed"
            );
        } else if (accessDeniedException instanceof InvalidCsrfTokenException) {
            error = new SecurityErrorResponse(
                    403,
                    "CSRF_TOKEN_INVALID",
                    "CSRF validation failed"
            );
        } else {
            error = new SecurityErrorResponse(
                    403,
                    "ACCESS_DENIED",
                    "Access is denied"
            );
        }
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}