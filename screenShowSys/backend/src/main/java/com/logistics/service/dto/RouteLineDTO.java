package com.logistics.service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RouteLineDTO {
    
    private Long routeId;
    private Long vehicleId;
    private String vehicleNo;
    
    private String startProvinceCode;
    private String startProvinceName;
    private BigDecimal startLng;
    private BigDecimal startLat;
    
    private String endProvinceCode;
    private String endProvinceName;
    private BigDecimal endLng;
    private BigDecimal endLat;
    
    private BigDecimal currentLng;
    private BigDecimal currentLat;
    
    private Integer status;
    private BigDecimal totalDistance;
}
