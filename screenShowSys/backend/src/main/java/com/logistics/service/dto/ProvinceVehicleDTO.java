package com.logistics.service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProvinceVehicleDTO {
    
    private String provinceCode;
    private String provinceName;
    private Long vehicleCount;
    private BigDecimal centerLng;
    private BigDecimal centerLat;
    
    public ProvinceVehicleDTO() {
        this.vehicleCount = 0L;
    }
    
    public ProvinceVehicleDTO(String provinceCode, String provinceName, Long vehicleCount, 
                              BigDecimal centerLng, BigDecimal centerLat) {
        this.provinceCode = provinceCode;
        this.provinceName = provinceName;
        this.vehicleCount = vehicleCount;
        this.centerLng = centerLng;
        this.centerLat = centerLat;
    }
}
