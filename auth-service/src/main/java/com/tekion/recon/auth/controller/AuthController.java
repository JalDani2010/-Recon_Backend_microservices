package com.tekion.recon.auth.controller;

import com.tekion.recon.auth.dto.AuthResponse;
import com.tekion.recon.auth.dto.LoginRequest;
import com.tekion.recon.auth.dto.SignupRequest;
import com.tekion.recon.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Authentication operations
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        log.info("POST /api/auth/signup - Signup request for: {}", request.getUsername());
        return ResponseEntity.ok().body(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login - Login request for: {}", request.getUsername());
        return ResponseEntity.ok().body(authService.login(request));
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestHeader("Authorization") String token) {
        log.info("GET /api/auth/validate - Validating token");
        String jwtToken = token.replace("Bearer ", "");
        return ResponseEntity.ok().body(authService.validateToken(jwtToken));
    }
}

