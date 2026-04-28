package com.logistics.service;

import com.logistics.entity.Vehicle;
import com.logistics.entity.VehicleLocationHistory;
import com.logistics.entity.VehicleStatus;
import com.logistics.repository.VehicleLocationHistoryRepository;
import com.logistics.repository.VehicleRepository;
import com.logistics.repository.VehicleStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VehicleStatusService {
    
    private final VehicleStatusRepository vehicleStatusRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleLocationHistoryRepository locationHistoryRepository;
    
    public VehicleStatus updateVehicleStatus(Long vehicleId, Integer status, 
                                              BigDecimal lng, BigDecimal lat, 
                                              BigDecimal speed, BigDecimal fuelLevel) {
        Optional<VehicleStatus> statusOpt = vehicleStatusRepository.findByVehicleId(vehicleId);
        
        VehicleStatus vehicleStatus;
        if (statusOpt.isPresent()) {
            vehicleStatus = statusOpt.get();
        } else {
            vehicleStatus = new VehicleStatus();
            vehicleStatus.setVehicleId(vehicleId);
        }
        
        if (status != null) {
            vehicleStatus.setStatus(status);
        }
        if (lng != null) {
            vehicleStatus.setCurrentLng(lng);
        }
        if (lat != null) {
            vehicleStatus.setCurrentLat(lat);
        }
        if (speed != null) {
            vehicleStatus.setSpeed(speed);
        }
        if (fuelLevel != null) {
            vehicleStatus.setFuelLevel(fuelLevel);
        }
        
        vehicleStatus = vehicleStatusRepository.save(vehicleStatus);
        
        if (lng != null && lat != null) {
            VehicleLocationHistory locationHistory = new VehicleLocationHistory();
            locationHistory.setVehicleId(vehicleId);
            locationHistory.setLng(lng);
            locationHistory.setLat(lat);
            locationHistory.setSpeed(speed != null ? speed : BigDecimal.ZERO);
            locationHistory.setRecordTime(LocalDateTime.now());
            locationHistoryRepository.save(locationHistory);
        }
        
        log.info("更新车辆状态: vehicleId={}, status={}, lng={}, lat={}", 
            vehicleId, status, lng, lat);
        
        return vehicleStatus;
    }
    
    public VehicleStatus getVehicleStatus(Long vehicleId) {
        return vehicleStatusRepository.findByVehicleId(vehicleId).orElse(null);
    }
    
    public boolean updateVehicleProvince(Long vehicleId, String provinceCode) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(vehicleId);
        if (!vehicleOpt.isPresent()) {
            return false;
        }
        
        Vehicle vehicle = vehicleOpt.get();
        vehicle.setCurrentProvinceCode(provinceCode);
        vehicleRepository.save(vehicle);
        
        log.info("更新车辆省份: vehicleId={}, provinceCode={}", vehicleId, provinceCode);
        return true;
    }
}
