package com.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicle_location_history")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VehicleLocationHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;
    
    @Column(name = "lng", nullable = false)
    private BigDecimal lng;
    
    @Column(name = "lat", nullable = false)
    private BigDecimal lat;
    
    @Column(name = "province_code")
    private String provinceCode;
    
    @Column(name = "speed")
    private BigDecimal speed;
    
    @Column(name = "record_time")
    private LocalDateTime recordTime;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", insertable = false, updatable = false)
    private Vehicle vehicle;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (recordTime == null) {
            recordTime = LocalDateTime.now();
        }
        if (speed == null) {
            speed = BigDecimal.ZERO;
        }
    }
}
