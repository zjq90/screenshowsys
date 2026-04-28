package com.logistics.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicle_routes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VehicleRoute {
    
    public static final int STATUS_PENDING = 0;
    public static final int STATUS_TRANSPORTING = 1;
    public static final int STATUS_COMPLETED = 2;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;
    
    @Column(name = "driver_id")
    private Long driverId;
    
    @Column(name = "start_province_code", nullable = false)
    private String startProvinceCode;
    
    @Column(name = "end_province_code", nullable = false)
    private String endProvinceCode;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "expected_arrival_time")
    private LocalDateTime expectedArrivalTime;
    
    @Column(name = "actual_arrival_time")
    private LocalDateTime actualArrivalTime;
    
    @Column(name = "status")
    private Integer status;
    
    @Column(name = "total_distance")
    private BigDecimal totalDistance;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", insertable = false, updatable = false)
    private Vehicle vehicle;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", insertable = false, updatable = false)
    private Driver driver;
    
    @Transient
    private String startProvinceName;
    
    @Transient
    private String endProvinceName;
    
    @Transient
    private Province startProvince;
    
    @Transient
    private Province endProvince;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = STATUS_PENDING;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
