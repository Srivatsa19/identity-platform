package com.identityplatform.security;

public record SecurityErrorResponse(
        int status,
        String code,
        String message
) {
}