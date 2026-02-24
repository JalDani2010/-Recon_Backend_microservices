package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.UserRole;
import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private User defaultUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(2L)
            .username("john_doe")
            .fullName("John Doe")
            .email("john@example.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(true)
            .build();

        defaultUser = User.builder()
            .id(1L)
            .username("default_user")
            .fullName("Default User")
            .email("default@example.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();
    }

    @Test
    void testGetUserByIdOrDefault_Success() {
        // Arrange
        when(userRepository.findById(2L)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserByIdOrDefault(2L);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("john_doe", result.getUsername());
        assertEquals("John Doe", result.getFullName());
    }

    @Test
    void testGetUserByIdOrDefault_FallbackToDefault() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(defaultUser));

        // Act
        User result = userService.getUserByIdOrDefault(999L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("default_user", result.getUsername());
    }

    @Test
    void testGetUserByIdOrDefault_DefaultUserNotFound() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserByIdOrDefault(999L);
        });

        assertTrue(exception.getMessage().contains("Default user not found"));
    }

    @Test
    void testGetUserByUsername_Success() {
        // Arrange
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserByUsername("john_doe");

        // Assert
        assertNotNull(result);
        assertEquals("john_doe", result.getUsername());
        assertEquals("John Doe", result.getFullName());
        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void testGetUserByUsername_NotFound() {
        // Arrange
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserByUsername("nonexistent_user");
        });

        assertEquals("User not found: nonexistent_user", exception.getMessage());
    }

    @Test
    void testGetUserByUsername_DifferentUser() {
        // Arrange
        User technicianUser = User.builder()
            .id(3L)
            .username("tech_user")
            .fullName("Tech User")
            .email("tech@example.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();

        when(userRepository.findByUsername("tech_user")).thenReturn(Optional.of(technicianUser));

        // Act
        User result = userService.getUserByUsername("tech_user");

        // Assert
        assertNotNull(result);
        assertEquals("tech_user", result.getUsername());
        assertEquals(UserRole.TECHNICIAN, result.getRole());
    }

    @Test
    void testGetUserByUsername_InactiveUser() {
        // Arrange
        User inactiveUser = User.builder()
            .id(4L)
            .username("inactive_user")
            .fullName("Inactive User")
            .email("inactive@example.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(false)
            .build();

        when(userRepository.findByUsername("inactive_user")).thenReturn(Optional.of(inactiveUser));

        // Act
        User result = userService.getUserByUsername("inactive_user");

        // Assert
        assertNotNull(result);
        assertFalse(result.getIsActive());
    }
}

