package com.identityplatform.authentication;

import com.identityplatform.user.User;

import java.util.UUID;

public class SecurityContext {

    public static final String ATTRIBUTE_NAME = "com.identityplatform.authentication.SecurityContext";
    private User user;
    private UUID sessionId;

    public User getUser() {
        return user;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setSessionId(UUID sessionId) {
        this.sessionId = sessionId;
    }

    public boolean isAuthenticated() {
        return user != null;
    }
}