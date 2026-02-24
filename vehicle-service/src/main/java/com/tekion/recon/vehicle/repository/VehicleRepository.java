package com.tekion.recon.vehicle.repository;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVin(String vin);

    List<Vehicle> findByCurrentStage(StageType stage);

    List<Vehicle> findByIsFrontlineReady(Boolean isFrontlineReady);

    @Query("SELECT v FROM Vehicle v WHERE v.currentStage = :stage " +
           "AND v.stageEnteredAt < :threshold")
    List<Vehicle> findVehiclesExceedingSla(
        @Param("stage") StageType stage,
        @Param("threshold") LocalDateTime threshold
    );

    @Query("SELECT v FROM Vehicle v WHERE v.blockerType IS NOT NULL " +
           "AND v.blockerType != 'NONE'")
    List<Vehicle> findVehiclesWithBlockers();

    @Query("SELECT v FROM Vehicle v WHERE v.isFrontlineReady = false " +
           "ORDER BY v.purchaseDate ASC")
    List<Vehicle> findAllInReconOrderByAge();

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.currentStage = :stage")
    Long countByStage(@Param("stage") StageType stage);

    @Query(value = "SELECT AVG(DATEDIFF('DAY', v.purchase_date, CURRENT_DATE)) FROM vehicles v " +
           "WHERE v.is_frontline_ready = false", nativeQuery = true)
    Double calculateAverageDaysInRecon();
}

