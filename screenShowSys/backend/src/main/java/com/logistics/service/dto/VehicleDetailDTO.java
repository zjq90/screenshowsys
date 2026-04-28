package com.logistics.service.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class VehicleDetailDTO {
    
    private Long id;
    private String vehicleNo;
    private String brand;
    private String model;
    private BigDecimal loadCapacity;
    private BigDecimal totalMileage;
    private LocalDate purchaseDate;
    private String currentProvinceCode;
    private String currentProvinceName;
    
    private Integer status;
    private String statusName;
    private BigDecimal currentLng;
    private BigDecimal currentLat;
    private BigDecimal speed;
    private BigDecimal fuelLevel;
    private LocalDateTime lastUpdateTime;
    
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String licenseType;
    
    private VehicleRouteDTO currentRoute;
    private List<LocationPointDTO> locationHistory;
    
    @Data
    public static class VehicleRouteDTO {
        private Long routeId;
        private String startProvinceCode;
        private String startProvinceName;
        private String endProvinceCode;
        private String endProvinceName;
        private LocalDateTime startTime;
        private LocalDateTime expectedArrivalTime;
        private BigDecimal totalDistance;
    }
    
    @Data
    public static class LocationPointDTO {
        private BigDecimal lng;
        private BigDecimal lat;
        private BigDecimal speed;
        private LocalDateTime recordTime;
    }
}
