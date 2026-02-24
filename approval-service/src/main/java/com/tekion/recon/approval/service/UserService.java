package com.tekion.recon.approval.service;

import com.tekion.recon.approval.model.User;
import com.tekion.recon.approval.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service for user operations
 * Follows Single Responsibility Principle - handles only user business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get user by ID
     * @param userId User ID
     * @return User entity
     * @throws RuntimeException if user not found
     */
    public User getUserById(Long userId) {
        log.debug("Fetching user with ID: {}", userId);
        return userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
    }

    /**
     * Get user by username
     * @param username Username
     * @return User entity
     * @throws RuntimeException if user not found
     */
    public User getUserByUsername(String username) {
        log.debug("Fetching user with username: {}", username);
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }
}

