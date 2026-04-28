package com.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicle_status")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VehicleStatus {
    
    public static final int STATUS_RUNNING = 1;
    public static final int STATUS_MAINTENANCE = 2;
    public static final int STATUS_FAULT = 3;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;
    
    @Column(name = "status")
    private Integer status;
    
    @Column(name = "current_lng")
    private BigDecimal currentLng;
    
    @Column(name = "current_lat")
    private BigDecimal currentLat;
    
    @Column(name = "speed")
    private BigDecimal speed;
    
    @Column(name = "fuel_level")
    private BigDecimal fuelLevel;
    
    @Column(name = "last_update_time")
    private LocalDateTime lastUpdateTime;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", insertable = false, updatable = false)
    private Vehicle vehicle;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        lastUpdateTime = LocalDateTime.now();
        if (status == null) {
            status = STATUS_RUNNING;
        }
        if (speed == null) {
            speed = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        lastUpdateTime = LocalDateTime.now();
    }
}
