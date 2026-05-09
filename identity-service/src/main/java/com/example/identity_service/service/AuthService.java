package com.example.identity_service.service;

import com.example.identity_service.dto.AuthRequest;
import com.example.identity_service.model.User;
import com.example.identity_service.repository.UserRepository;

import com.example.identity_service.dto.LoginRequest;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {

    private static final Set<String> REGISTRABLE_ROLES = Set.of("ADMIN", "PROJECT_USER");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(AuthRequest request) {
        // 1. Check if user already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "Username already exists!";
        }

        // 2. Create new user and hash the password
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(resolveRegistrableRole(request.getRole()));

        // 3. Save to database
        userRepository.save(user);
        return "User registered successfully!";
    }
    public String login(LoginRequest request) {
        // 1. Find user by username
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // 2. Check if the raw password matches the hashed password in DB
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return jwtService.generateToken(user.getUsername(), user.getRole());
        }

        return "Invalid password!";
    }

    private String resolveRegistrableRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return "PROJECT_USER";
        }

        String normalized = requestedRole.trim().toUpperCase(Locale.ROOT);
        if (!REGISTRABLE_ROLES.contains(normalized)) {
            return "PROJECT_USER";
        }

        return normalized;
    }
}