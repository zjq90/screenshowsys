package com.logistics.controller;

import com.logistics.service.DashboardService;
import com.logistics.service.dto.ProvinceVehicleDTO;
import com.logistics.service.dto.RouteLineDTO;
import com.logistics.service.dto.VehicleStatisticsDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        VehicleStatisticsDTO statistics = dashboardService.getStatistics();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", statistics);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/province-vehicles")
    public ResponseEntity<Map<String, Object>> getProvinceVehicles() {
        List<ProvinceVehicleDTO> provinceVehicles = dashboardService.getProvinceVehicleCounts();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", provinceVehicles);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/route-lines")
    public ResponseEntity<Map<String, Object>> getRouteLines() {
        List<RouteLineDTO> routeLines = dashboardService.getActiveRouteLines();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", routeLines);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/fault-rate")
    public ResponseEntity<Map<String, Object>> getFaultRate() {
        Map<String, Object> faultData = dashboardService.getFaultRateData();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", faultData);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/all-data")
    public ResponseEntity<Map<String, Object>> getAllData() {
        Map<String, Object> allData = new HashMap<>();
        
        allData.put("statistics", dashboardService.getStatistics());
        allData.put("provinceVehicles", dashboardService.getProvinceVehicleCounts());
        allData.put("routeLines", dashboardService.getActiveRouteLines());
        allData.put("faultRate", dashboardService.getFaultRateData());
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", allData);
        
        return ResponseEntity.ok(result);
    }
}
