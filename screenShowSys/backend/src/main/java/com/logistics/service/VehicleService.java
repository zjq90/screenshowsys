package com.logistics.service;

import com.logistics.entity.*;
import com.logistics.repository.*;
import com.logistics.service.dto.VehicleDetailDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleService {
    
    private final VehicleRepository vehicleRepository;
    private final VehicleStatusRepository vehicleStatusRepository;
    private final VehicleRouteRepository vehicleRouteRepository;
    private final VehicleLocationHistoryRepository locationHistoryRepository;
    private final DriverRepository driverRepository;
    private final ProvinceRepository provinceRepository;
    
    public VehicleDetailDTO getVehicleDetail(Long vehicleId) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(vehicleId);
        if (!vehicleOpt.isPresent()) {
            return null;
        }
        
        Vehicle vehicle = vehicleOpt.get();
        VehicleDetailDTO dto = new VehicleDetailDTO();
        
        dto.setId(vehicle.getId());
        dto.setVehicleNo(vehicle.getVehicleNo());
        dto.setBrand(vehicle.getBrand());
        dto.setModel(vehicle.getModel());
        dto.setLoadCapacity(vehicle.getLoadCapacity());
        dto.setTotalMileage(vehicle.getTotalMileage());
        dto.setPurchaseDate(vehicle.getPurchaseDate());
        dto.setCurrentProvinceCode(vehicle.getCurrentProvinceCode());
        
        if (vehicle.getCurrentProvinceCode() != null) {
            provinceRepository.findByProvinceCode(vehicle.getCurrentProvinceCode())
                .ifPresent(p -> dto.setCurrentProvinceName(p.getProvinceName()));
        }
        
        Optional<VehicleStatus> statusOpt = vehicleStatusRepository.findByVehicleId(vehicleId);
        if (statusOpt.isPresent()) {
            VehicleStatus status = statusOpt.get();
            dto.setStatus(status.getStatus());
            dto.setStatusName(getStatusName(status.getStatus()));
            dto.setCurrentLng(status.getCurrentLng());
            dto.setCurrentLat(status.getCurrentLat());
            dto.setSpeed(status.getSpeed());
            dto.setFuelLevel(status.getFuelLevel());
            dto.setLastUpdateTime(status.getLastUpdateTime());
        }
        
        Optional<VehicleRoute> activeRouteOpt = vehicleRouteRepository.findByVehicleIdAndStatus(
            vehicleId, VehicleRoute.STATUS_TRANSPORTING);
        if (activeRouteOpt.isPresent()) {
            VehicleRoute route = activeRouteOpt.get();
            VehicleDetailDTO.VehicleRouteDTO routeDTO = new VehicleDetailDTO.VehicleRouteDTO();
            routeDTO.setRouteId(route.getId());
            routeDTO.setStartProvinceCode(route.getStartProvinceCode());
            routeDTO.setEndProvinceCode(route.getEndProvinceCode());
            routeDTO.setStartTime(route.getStartTime());
            routeDTO.setExpectedArrivalTime(route.getExpectedArrivalTime());
            routeDTO.setTotalDistance(route.getTotalDistance());
            
            provinceRepository.findByProvinceCode(route.getStartProvinceCode())
                .ifPresent(p -> routeDTO.setStartProvinceName(p.getProvinceName()));
            provinceRepository.findByProvinceCode(route.getEndProvinceCode())
                .ifPresent(p -> routeDTO.setEndProvinceName(p.getProvinceName()));
            
            dto.setCurrentRoute(routeDTO);
            
            if (route.getDriverId() != null) {
                driverRepository.findById(route.getDriverId()).ifPresent(driver -> {
                    dto.setDriverId(driver.getId());
                    dto.setDriverName(driver.getDriverName());
                    dto.setDriverPhone(driver.getPhone());
                    dto.setLicenseType(driver.getLicenseType());
                });
            }
        }
        
        List<VehicleLocationHistory> locationHistory = locationHistoryRepository
            .findByVehicleIdOrderByRecordTimeAsc(vehicleId);
        
        List<VehicleDetailDTO.LocationPointDTO> locationPoints = locationHistory.stream()
            .map(lh -> {
                VehicleDetailDTO.LocationPointDTO point = new VehicleDetailDTO.LocationPointDTO();
                point.setLng(lh.getLng());
                point.setLat(lh.getLat());
                point.setSpeed(lh.getSpeed());
                point.setRecordTime(lh.getRecordTime());
                return point;
            })
            .collect(Collectors.toList());
        
        dto.setLocationHistory(locationPoints);
        
        return dto;
    }
    
    public List<VehicleDetailDTO> getVehiclesByProvince(String provinceCode) {
        List<Vehicle> vehicles = vehicleRepository.findByCurrentProvinceCode(provinceCode);
        
        return vehicles.stream()
            .map(v -> getVehicleDetail(v.getId()))
            .collect(Collectors.toList());
    }
    
    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case VehicleStatus.STATUS_RUNNING: return "运行中";
            case VehicleStatus.STATUS_MAINTENANCE: return "维护中";
            case VehicleStatus.STATUS_FAULT: return "故障";
            default: return "未知";
        }
    }
}
