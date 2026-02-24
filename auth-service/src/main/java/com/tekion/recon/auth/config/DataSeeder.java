package com.tekion.recon.auth.config;

import com.tekion.recon.auth.model.User;
import com.tekion.recon.auth.repository.UserRepository;
import com.tekion.recon.shared.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data seeder for Auth Service
 * Seeds sample users with BCrypt hashed passwords
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Seeding database with sample users...");
            seedUsers();
            log.info("Database seeding completed!");
        } else {
            log.info("Database already contains users. Skipping seeding.");
        }
    }

    private void seedUsers() {
        // Admin user - password: admin123
        createUser("admin", "admin123", "Admin User", "admin@tekion.com", UserRole.ADMIN);

        // Recon Manager - password: manager123
        createUser("manager", "manager123", "John Manager", "manager@tekion.com", UserRole.RECON_MANAGER);

        // Technician - password: tech123
        createUser("technician", "tech123", "Mike Technician", "tech@tekion.com", UserRole.TECHNICIAN);

        // Sales Manager - password: sales123
        createUser("sales", "sales123", "Sarah Sales", "sales@tekion.com", UserRole.USED_CAR_MANAGER);

        log.info("Created 4 sample users with BCrypt hashed passwords");
        log.info("Login credentials:");
        log.info("  - admin / admin123 (ADMIN)");
        log.info("  - manager / manager123 (RECON_MANAGER)");
        log.info("  - technician / tech123 (TECHNICIAN)");
        log.info("  - sales / sales123 (SALES_MANAGER)");
    }

    private void createUser(String username, String plainPassword, String fullName, String email, UserRole role) {
        User user = User.builder()
            .username(username)
            .password(passwordEncoder.encode(plainPassword))
            .fullName(fullName)
            .email(email)
            .role(role)
            .isActive(true)
            .build();

        userRepository.save(user);
        log.debug("Created user: {} with role: {}", username, role);
    }
}

