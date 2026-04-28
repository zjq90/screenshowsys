package com.logistics.controller;

import com.logistics.entity.VehicleStatus;
import com.logistics.service.VehicleStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicle-status")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VehicleStatusController {
    
    private final VehicleStatusService vehicleStatusService;
    
    @PutMapping("/{vehicleId}")
    public ResponseEntity<Map<String, Object>> updateVehicleStatus(
            @PathVariable Long vehicleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) BigDecimal lng,
            @RequestParam(required = false) BigDecimal lat,
            @RequestParam(required = false) BigDecimal speed,
            @RequestParam(required = false) BigDecimal fuelLevel) {
        
        VehicleStatus updated = vehicleStatusService.updateVehicleStatus(
            vehicleId, status, lng, lat, speed, fuelLevel);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", updated);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{vehicleId}")
    public ResponseEntity<Map<String, Object>> getVehicleStatus(@PathVariable Long vehicleId) {
        VehicleStatus status = vehicleStatusService.getVehicleStatus(vehicleId);
        
        Map<String, Object> result = new HashMap<>();
        if (status == null) {
            result.put("code", 404);
            result.put("message", "车辆状态不存在");
            return ResponseEntity.ok(result);
        }
        
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", status);
        
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/{vehicleId}/province")
    public ResponseEntity<Map<String, Object>> updateVehicleProvince(
            @PathVariable Long vehicleId,
            @RequestParam String provinceCode) {
        
        boolean success = vehicleStatusService.updateVehicleProvince(vehicleId, provinceCode);
        
        Map<String, Object> result = new HashMap<>();
        if (!success) {
            result.put("code", 404);
            result.put("message", "车辆不存在");
            return ResponseEntity.ok(result);
        }
        
        result.put("code", 200);
        result.put("message", "success");
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulateVehicleMove(
            @RequestBody SimulateRequest request) {
        
        VehicleStatus updated = vehicleStatusService.updateVehicleStatus(
            request.getVehicleId(),
            request.getStatus(),
            request.getLng(),
            request.getLat(),
            request.getSpeed(),
            request.getFuelLevel()
        );
        
        if (request.getProvinceCode() != null) {
            vehicleStatusService.updateVehicleProvince(
                request.getVehicleId(), 
                request.getProvinceCode()
            );
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "模拟成功");
        result.put("data", updated);
        
        return ResponseEntity.ok(result);
    }
    
    @lombok.Data
    public static class SimulateRequest {
        private Long vehicleId;
        private Integer status;
        private BigDecimal lng;
        private BigDecimal lat;
        private BigDecimal speed;
        private BigDecimal fuelLevel;
        private String provinceCode;
    }
}
