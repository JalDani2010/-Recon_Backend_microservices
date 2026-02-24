package com.tekion.recon.auth.service;

import com.tekion.recon.auth.dto.AuthResponse;
import com.tekion.recon.auth.dto.LoginRequest;
import com.tekion.recon.auth.dto.SignupRequest;
import com.tekion.recon.auth.model.User;
import com.tekion.recon.auth.repository.UserRepository;
import com.tekion.recon.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for authentication operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        log.info("Signup request for username: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .fullName(request.getFullName())
            .email(request.getEmail())
            .role(request.getRole())
            .isActive(true)
            .build();

        User savedUser = userRepository.save(user);
        log.info("User created: {}", savedUser.getUsername());

        String token = jwtUtil.generateToken(
            savedUser.getUsername(),
            savedUser.getId(),
            savedUser.getRole().name()
        );

        return buildAuthResponse(savedUser, token);
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Login request for username: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!user.getIsActive()) {
            throw new RuntimeException("User account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(
            user.getUsername(),
            user.getId(),
            user.getRole().name()
        );

        log.info("User logged in: {}", user.getUsername());

        return buildAuthResponse(user, token);
    }

    public Boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
            .token(token)
            .type("Bearer")
            .userId(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .role(user.getRole())
            .build();
    }
}

