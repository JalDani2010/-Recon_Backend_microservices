package com.tekion.recon.approval.service;

import com.tekion.recon.approval.model.User;
import com.tekion.recon.approval.repository.UserRepository;
import com.tekion.recon.shared.enums.UserRole;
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

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .username("john_doe")
            .fullName("John Doe")
            .email("john@example.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(true)
            .build();
    }

    @Test
    void testGetUserById_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("john_doe", result.getUsername());
        assertEquals("John Doe", result.getFullName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals(UserRole.RECON_MANAGER, result.getRole());
        assertTrue(result.getIsActive());
    }

    @Test
    void testGetUserById_NotFound() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserById(999L);
        });

        assertEquals("User not found with ID: 999", exception.getMessage());
    }

    @Test
    void testGetUserById_WithDifferentRole() {
        // Arrange
        User technicianUser = User.builder()
            .id(2L)
            .username("tech_user")
            .fullName("Tech User")
            .email("tech@example.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(technicianUser));

        // Act
        User result = userService.getUserById(2L);

        // Assert
        assertNotNull(result);
        assertEquals(UserRole.TECHNICIAN, result.getRole());
        assertEquals("tech_user", result.getUsername());
    }

    @Test
    void testGetUserById_InactiveUser() {
        // Arrange
        User inactiveUser = User.builder()
            .id(3L)
            .username("inactive_user")
            .fullName("Inactive User")
            .email("inactive@example.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(false)
            .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(inactiveUser));

        // Act
        User result = userService.getUserById(3L);

        // Assert
        assertNotNull(result);
        assertFalse(result.getIsActive());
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
        User anotherUser = User.builder()
            .id(4L)
            .username("sales_user")
            .fullName("Sales User")
            .email("sales@example.com")
            .role(UserRole.USED_CAR_MANAGER)
            .isActive(true)
            .build();

        when(userRepository.findByUsername("sales_user")).thenReturn(Optional.of(anotherUser));

        // Act
        User result = userService.getUserByUsername("sales_user");

        // Assert
        assertNotNull(result);
        assertEquals("sales_user", result.getUsername());
        assertEquals(UserRole.USED_CAR_MANAGER, result.getRole());
    }

    @Test
    void testGetUserByUsername_CaseSensitive() {
        // Arrange
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(testUser));
        when(userRepository.findByUsername("JOHN_DOE")).thenReturn(Optional.empty());

        // Act & Assert
        User result = userService.getUserByUsername("john_doe");
        assertNotNull(result);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserByUsername("JOHN_DOE");
        });
        assertEquals("User not found: JOHN_DOE", exception.getMessage());
    }
}

