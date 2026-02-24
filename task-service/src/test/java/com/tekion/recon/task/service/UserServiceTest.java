package com.tekion.recon.task.service;

import com.tekion.recon.shared.enums.UserRole;
import com.tekion.recon.task.model.User;
import com.tekion.recon.task.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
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
    void testGetUserById_AdminUser() {
        // Arrange
        User adminUser = User.builder()
            .id(4L)
            .username("admin_user")
            .fullName("Admin User")
            .email("admin@example.com")
            .role(UserRole.ADMIN)
            .isActive(true)
            .build();

        when(userRepository.findById(4L)).thenReturn(Optional.of(adminUser));

        // Act
        User result = userService.getUserById(4L);

        // Assert
        assertNotNull(result);
        assertEquals(UserRole.ADMIN, result.getRole());
        assertEquals("admin_user", result.getUsername());
    }

    @Test
    void testGetUserById_UsedCarManager() {
        // Arrange
        User usedCarManager = User.builder()
            .id(5L)
            .username("sales_user")
            .fullName("Sales User")
            .email("sales@example.com")
            .role(UserRole.USED_CAR_MANAGER)
            .isActive(true)
            .build();

        when(userRepository.findById(5L)).thenReturn(Optional.of(usedCarManager));

        // Act
        User result = userService.getUserById(5L);

        // Assert
        assertNotNull(result);
        assertEquals(UserRole.USED_CAR_MANAGER, result.getRole());
        assertEquals("sales_user", result.getUsername());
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
    }

    @Test
    void testGetUserByUsername_NotFound() {
        // Arrange
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserByUsername("nonexistent");
        });

        assertEquals("User not found: nonexistent", exception.getMessage());
    }

    @Test
    void testGetUserByUsername_DifferentUser() {
        // Arrange
        User anotherUser = User.builder()
            .id(6L)
            .username("jane_smith")
            .fullName("Jane Smith")
            .email("jane@example.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();

        when(userRepository.findByUsername("jane_smith")).thenReturn(Optional.of(anotherUser));

        // Act
        User result = userService.getUserByUsername("jane_smith");

        // Assert
        assertNotNull(result);
        assertEquals("jane_smith", result.getUsername());
        assertEquals(UserRole.TECHNICIAN, result.getRole());
    }
}

