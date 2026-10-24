package com.identityplatform.authentication;

import com.identityplatform.session.CreatedSession;
import com.identityplatform.session.SessionService;
import com.identityplatform.user.User;
import com.identityplatform.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;
    private final String dummyPasswordHash;

    public AuthenticationService(UserRepository userRepository, PasswordHasher passwordHasher, SessionService sessionService) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.sessionService = sessionService;
        this.dummyPasswordHash = passwordHasher.hash("dummy-password-never-used-for-login");
    }

    public CreatedSession authenticate(String email, String password, String existingToken) {
        String normalizedEmail = email.trim().toLowerCase();
        Optional<User> optionalUser = userRepository.findByEmail(normalizedEmail);

        String hashToVerify = optionalUser.map(User::getPasswordHash).orElse(dummyPasswordHash);

        boolean passwordMatches = passwordHasher.verify(password, hashToVerify);

        if (optionalUser.isEmpty() || !passwordMatches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return sessionService.rotateSession(optionalUser.get(), existingToken);
    }
}