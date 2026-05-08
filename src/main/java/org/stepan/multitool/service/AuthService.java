package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.AuthRequestDto;
import org.stepan.multitool.model.dto.AuthResponseDto;
import org.stepan.multitool.model.entity.User;
import org.stepan.multitool.repository.UserRepository;
import org.stepan.multitool.security.JwtTokenProvider;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponseDto register(AuthRequestDto request) {
        // Validate input
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new ValidationException("Username cannot be empty");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ValidationException("Password cannot be empty");
        }

        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ValidationException("Username already taken");
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        user = userRepository.save(user);
        log.info("User registered: {}", user.getEmail());

        // Generate token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        LocalDateTime expiresAt = jwtTokenProvider.getExpirationTime(token);

        return AuthResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(token)
                .tokenExpiresAt(expiresAt)
                .build();
    }

    public AuthResponseDto login(AuthRequestDto request) {
        // Validate input
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ValidationException("Password cannot be empty");
        }

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ValidationException("Invalid email or password"));

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ValidationException("Invalid email or password");
        }

        log.info("User logged in: {}", user.getEmail());

        // Generate token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        LocalDateTime expiresAt = jwtTokenProvider.getExpirationTime(token);

        return AuthResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .token(token)
                .tokenExpiresAt(expiresAt)
                .build();
    }

    public boolean verifyToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    public Long getUserIdFromToken(String token) {
        return jwtTokenProvider.getUserIdFromToken(token);
    }

    public LocalDateTime getTokenExpirationTime(String token) {
        return jwtTokenProvider.getExpirationTime(token);
    }
}

