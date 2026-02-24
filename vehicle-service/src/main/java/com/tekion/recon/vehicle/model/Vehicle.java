package com.tekion.recon.vehicle.model;

import com.tekion.recon.shared.enums.StageType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 17)
    private String vin;
    
    @Column(nullable = false)
    private String make;
    
    @Column(nullable = false)
    private String model;
    
    @Column(name = "\"year\"", nullable = false)
    private Integer year;
    
    private String color;
    
    private Integer mileage;
    
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "purchase_price")
    private Double purchasePrice;

    @Column(name = "target_sale_price")
    private Double targetSalePrice;

    @Column(name = "actual_sale_price")
    private Double actualSalePrice;

    @Column(name = "sale_date")
    private LocalDate saleDate;

    @Column(name = "current_stage", nullable = false)
    @Enumerated(EnumType.STRING)
    private StageType currentStage;
    
    @Column(name = "stage_entered_at")
    private LocalDateTime stageEnteredAt;
    
    @Column(name = "estimated_completion_date")
    private LocalDate estimatedCompletionDate;
    
    @Column(name = "estimated_cost")
    private Double estimatedCost;
    
    @Column(name = "actual_cost")
    private Double actualCost;
    
    @Column(name = "is_frontline_ready")
    private Boolean isFrontlineReady = false;
    
    @Column(name = "blocker_type")
    @Enumerated(EnumType.STRING)
    private BlockerType blockerType;

    @Column(name = "blocker_description")
    private String blockerDescription;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (stageEnteredAt == null) {
            stageEnteredAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

