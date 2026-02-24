package com.tekion.recon.vehicle.repository;

import com.tekion.recon.vehicle.config.TestConfig;
import com.tekion.recon.vehicle.model.BlockerType;
import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(excludeAutoConfiguration = KafkaAutoConfiguration.class)
@ActiveProfiles("test")
@Import(TestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class VehicleRepositoryTest {
    
    @Autowired
    private VehicleRepository vehicleRepository;
    
    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();
    }
    
    @Test
    void testFindByVin() {
        // Arrange
        Vehicle vehicle = createTestVehicle("1HGBH41JXMN109186", StageType.INTERNAL_WORK);
        vehicleRepository.save(vehicle);
        
        // Act
        Optional<Vehicle> result = vehicleRepository.findByVin("1HGBH41JXMN109186");
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("Honda", result.get().getMake());
        assertEquals("Accord", result.get().getModel());
    }
    
    @Test
    void testFindByCurrentStage() {
        // Arrange
        vehicleRepository.save(createTestVehicle("VIN1", StageType.INTERNAL_WORK));
        vehicleRepository.save(createTestVehicle("VIN2", StageType.VENDOR_WORK));
        vehicleRepository.save(createTestVehicle("VIN3", StageType.INTERNAL_WORK));
        
        // Act
        List<Vehicle> result = vehicleRepository.findByCurrentStage(StageType.INTERNAL_WORK);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(v -> v.getCurrentStage() == StageType.INTERNAL_WORK));
    }
    
    @Test
    void testFindByIsFrontlineReady() {
        // Arrange
        Vehicle v1 = createTestVehicle("VIN1", StageType.INTERNAL_WORK);
        v1.setIsFrontlineReady(false);
        vehicleRepository.save(v1);
        
        Vehicle v2 = createTestVehicle("VIN2", StageType.READY_FOR_SALE);
        v2.setIsFrontlineReady(true);
        vehicleRepository.save(v2);
        
        // Act
        List<Vehicle> result = vehicleRepository.findByIsFrontlineReady(false);
        
        // Assert
        assertEquals(1, result.size());
        assertEquals("VIN1", result.get(0).getVin());
        assertFalse(result.get(0).getIsFrontlineReady());
    }
    
    @Test
    void testFindVehiclesWithBlockers() {
        // Arrange
        Vehicle v1 = createTestVehicle("VIN1", StageType.INTERNAL_WORK);
        v1.setBlockerType(BlockerType.PARTS_HOLD);
        vehicleRepository.save(v1);
        
        Vehicle v2 = createTestVehicle("VIN2", StageType.VENDOR_WORK);
        v2.setBlockerType(BlockerType.NONE);
        vehicleRepository.save(v2);
        
        Vehicle v3 = createTestVehicle("VIN3", StageType.APPROVAL_PENDING);
        v3.setBlockerType(BlockerType.VENDOR_DELAY);
        vehicleRepository.save(v3);
        
        // Act
        List<Vehicle> result = vehicleRepository.findVehiclesWithBlockers();
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(v -> v.getBlockerType() != BlockerType.NONE));
    }
    
    private Vehicle createTestVehicle(String vin, StageType stage) {
        return Vehicle.builder()
            .vin(vin)
            .make("Honda")
            .model("Accord")
            .year(2022)
            .currentStage(stage)
            .stageEnteredAt(LocalDateTime.now())
            .purchaseDate(LocalDate.now())
            .isFrontlineReady(false)
            .blockerType(BlockerType.NONE)
            .estimatedCost(1200.0)
            .actualCost(0.0)
            .build();
    }
}

