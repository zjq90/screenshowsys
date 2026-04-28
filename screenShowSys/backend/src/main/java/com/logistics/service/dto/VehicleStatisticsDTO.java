package com.logistics.service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class VehicleStatisticsDTO {
    
    private Long totalVehicles;
    private Long runningVehicles;
    private Long maintenanceVehicles;
    private Long faultVehicles;
    private Double totalMileage;
    private Long activeRoutes;
    
    public VehicleStatisticsDTO() {
        this.totalVehicles = 0L;
        this.runningVehicles = 0L;
        this.maintenanceVehicles = 0L;
        this.faultVehicles = 0L;
        this.totalMileage = 0.0;
        this.activeRoutes = 0L;
    }
}
