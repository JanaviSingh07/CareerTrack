package com.careertrack.service;

import com.careertrack.entity.User;
import com.careertrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder,
                          @Value("${ADMIN_EMAIL:}") String email,
                          @Value("${ADMIN_PASSWORD:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email == null || email.trim().isEmpty() || password == null || password.length() < 12) {
            throw new IllegalStateException("Set ADMIN_EMAIL and ADMIN_PASSWORD (at least 12 characters) for the production admin account.");
        }
        if (!userRepository.findByEmail(email).isPresent()) {
            userRepository.save(new User("Placement Administrator", email.trim().toLowerCase(),
                    passwordEncoder.encode(password), "ROLE_ADMIN"));
        }
    }
}
