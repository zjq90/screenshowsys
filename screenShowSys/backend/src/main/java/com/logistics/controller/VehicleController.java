package com.logistics.controller;

import com.logistics.service.VehicleService;
import com.logistics.service.dto.VehicleDetailDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VehicleController {
    
    private final VehicleService vehicleService;
    
    @GetMapping("/{vehicleId}")
    public ResponseEntity<Map<String, Object>> getVehicleDetail(@PathVariable Long vehicleId) {
        VehicleDetailDTO vehicleDetail = vehicleService.getVehicleDetail(vehicleId);
        
        Map<String, Object> result = new HashMap<>();
        if (vehicleDetail == null) {
            result.put("code", 404);
            result.put("message", "车辆不存在");
            return ResponseEntity.ok(result);
        }
        
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", vehicleDetail);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/province/{provinceCode}")
    public ResponseEntity<Map<String, Object>> getVehiclesByProvince(@PathVariable String provinceCode) {
        List<VehicleDetailDTO> vehicles = vehicleService.getVehiclesByProvince(provinceCode);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", vehicles);
        
        return ResponseEntity.ok(result);
    }
}
