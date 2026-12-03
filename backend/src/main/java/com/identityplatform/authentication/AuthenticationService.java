package com.identityplatform.authentication;

import com.identityplatform.security.IdentityUserDetails;
import com.identityplatform.session.CreatedSession;
import com.identityplatform.session.SessionService;
import com.identityplatform.user.User;
import com.identityplatform.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final SessionService sessionService;

    public AuthenticationService(AuthenticationManager authenticationManager, UserRepository userRepository, SessionService sessionService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.sessionService = sessionService;
    }

    public CreatedSession authenticate(String email, String password, String existingToken) {
        String normalizedEmail = email.trim().toLowerCase();
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken.unauthenticated(normalizedEmail, password);
        Authentication authenticationResult;
        try {
            authenticationResult = authenticationManager.authenticate(authenticationRequest);
            System.out.println(
                    "Authentication type: " +
                            authenticationResult.getClass().getSimpleName()
            );

            System.out.println(
                    "Credentials erased: " +
                            (authenticationResult.getCredentials() == null)
            );

            System.out.println(
                    "Principal type: " +
                            authenticationResult.getPrincipal()
                                    .getClass()
                                    .getSimpleName()
            );
        } catch (AuthenticationException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        IdentityUserDetails userDetails = (IdentityUserDetails) authenticationResult.getPrincipal();
        // Loading the user again because rotateSession uses the JPA user entity and
        User user = userRepository.findById(userDetails.id()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return sessionService.rotateSession(user, existingToken);
    }
}