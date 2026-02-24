package com.tekion.recon.vehicle.service;

import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.repository.UserRepository;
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
     * Get user by ID with fallback to default user
     * @param userId User ID
     * @return User entity
     * @throws RuntimeException if user not found and default user not found
     */
    public User getUserByIdOrDefault(Long userId) {
        log.debug("Fetching user with ID: {}", userId);
        
        return userRepository.findById(userId)
            .orElseGet(() -> {
                log.warn("User with ID {} not found, using default user", userId);
                return getDefaultUser();
            });
    }

    /**
     * Get default user (ID = 1)
     * @return Default user entity
     * @throws RuntimeException if default user not found
     */
    private User getDefaultUser() {
        return userRepository.findById(1L)
            .orElseThrow(() -> new RuntimeException("Default user not found. Please seed the database."));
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

