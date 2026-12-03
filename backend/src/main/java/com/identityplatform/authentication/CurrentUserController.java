package com.identityplatform.authentication;

import com.identityplatform.security.IdentityPrincipal;
import com.identityplatform.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/me")
public class CurrentUserController {

    @GetMapping
    public CurrentUserResponse me(@AuthenticationPrincipal IdentityPrincipal principal) {

        return new CurrentUserResponse(principal.userId(), principal.email());
    }
}