package com.identityplatform.authentication;

import com.identityplatform.user.User;
import com.identityplatform.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordHasher;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }


    public User register(String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        String passwordHash = passwordHasher.encode(password);
        User user = new User(normalizedEmail, passwordHash);
        return userRepository.save(user);
    }

}