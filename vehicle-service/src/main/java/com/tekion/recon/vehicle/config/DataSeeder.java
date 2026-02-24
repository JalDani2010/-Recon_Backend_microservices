package com.tekion.recon.vehicle.config;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.shared.enums.UserRole;
import com.tekion.recon.vehicle.model.BlockerType;
import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.UserRepository;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (vehicleRepository.count() == 0) {
            log.info("Seeding database with sample data...");
            seedUsers();
            seedVehicles();
            log.info("Database seeding completed!");
        } else {
            log.info("Database already contains data. Skipping seeding.");
        }
    }

    private void seedUsers() {
        // Check if users already exist (they might be created by auth-service)
        if (userRepository.findByUsername("manager").isPresent()) {
            log.info("Users already exist. Skipping user seeding.");
            return;
        }

        User manager = User.builder()
            .username("manager")
            .password("$2a$10$dummyHashedPassword") // In production, use BCrypt
            .fullName("John Manager")
            .email("manager@tekion.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(true)
            .build();

        User technician = User.builder()
            .username("technician")
            .password("$2a$10$dummyHashedPassword")
            .fullName("Mike Technician")
            .email("tech@tekion.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();

        User admin = User.builder()
            .username("admin")
            .password("$2a$10$dummyHashedPassword")
            .fullName("Admin User")
            .email("admin@tekion.com")
            .role(UserRole.ADMIN)
            .isActive(true)
            .build();

        userRepository.save(manager);
        userRepository.save(technician);
        userRepository.save(admin);

        log.info("Created 3 users");
    }

    private void seedVehicles() {
        Random random = new Random();
        
        // Create 10 sample vehicles in different stages
        createVehicle("1HGBH41JXMN109186", "Honda", "Accord", 2021, StageType.ACQUISITION, null, 1);
        createVehicle("2HGFG12878H542890", "Honda", "Civic", 2020, StageType.INTERNAL_WORK, BlockerType.PARTS_HOLD, 3);
        createVehicle("3VWFE21C04M000001", "Volkswagen", "Jetta", 2019, StageType.VENDOR_WORK, null, 5);
        createVehicle("4T1BF1FK5CU123456", "Toyota", "Camry", 2022, StageType.APPROVAL_PENDING, BlockerType.APPROVAL_PENDING, 2);
        createVehicle("5YJSA1E14HF123456", "Tesla", "Model S", 2021, StageType.READY_FOR_SALE, null, 1);
        createVehicle("1FTFW1ET5DFC10312", "Ford", "F-150", 2020, StageType.INTERNAL_WORK, null, 4);
        createVehicle("1G1ZD5ST8LF123456", "Chevrolet", "Malibu", 2019, StageType.VENDOR_WORK, BlockerType.VENDOR_DELAY, 6);
        createVehicle("WBADT43452G123456", "BMW", "3 Series", 2021, StageType.ACQUISITION, null, 2);
        createVehicle("WDDGF8AB9FR123456", "Mercedes", "C-Class", 2020, StageType.INTERNAL_WORK, null, 3);
        createVehicle("JM1BL1SF8A1123456", "Mazda", "Mazda3", 2019, StageType.READY_FOR_SALE, null, 1);

        log.info("Created 10 sample vehicles");
    }

    private void createVehicle(
        String vin,
        String make,
        String model,
        int year,
        StageType stage,
        BlockerType blocker,
        int daysAgo
    ) {
        Vehicle vehicle = Vehicle.builder()
            .vin(vin)
            .make(make)
            .model(model)
            .year(year)
            .color("Black")
            .mileage(35000 + new Random().nextInt(50000))
            .purchaseDate(LocalDate.now().minusDays(daysAgo + 2))
            .currentStage(stage)
            .stageEnteredAt(LocalDateTime.now().minusDays(daysAgo))
            .estimatedCost(1000.0 + new Random().nextDouble() * 2000)
            .isFrontlineReady(stage == StageType.READY_FOR_SALE)
            .blockerType(blocker != null ? blocker : BlockerType.NONE)
            .blockerDescription(blocker != null ? "Sample blocker description" : null)
            .build();

        vehicleRepository.save(vehicle);
    }
}

