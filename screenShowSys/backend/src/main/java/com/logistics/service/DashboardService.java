package com.logistics.service;

import com.logistics.entity.Province;
import com.logistics.entity.VehicleRoute;
import com.logistics.entity.VehicleStatus;
import com.logistics.repository.*;
import com.logistics.service.dto.ProvinceVehicleDTO;
import com.logistics.service.dto.RouteLineDTO;
import com.logistics.service.dto.VehicleStatisticsDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {
    
    private final VehicleRepository vehicleRepository;
    private final VehicleStatusRepository vehicleStatusRepository;
    private final VehicleRouteRepository vehicleRouteRepository;
    private final ProvinceRepository provinceRepository;
    
    public VehicleStatisticsDTO getStatistics() {
        VehicleStatisticsDTO dto = new VehicleStatisticsDTO();
        
        dto.setTotalVehicles(vehicleRepository.countTotalVehicles());
        dto.setRunningVehicles(vehicleStatusRepository.countRunning());
        dto.setMaintenanceVehicles(vehicleStatusRepository.countMaintenance());
        dto.setFaultVehicles(vehicleStatusRepository.countFault());
        
        Double totalMileage = vehicleRepository.sumTotalMileage();
        dto.setTotalMileage(totalMileage != null ? totalMileage : 0.0);
        
        dto.setActiveRoutes(vehicleRouteRepository.countActiveRoutes());
        
        return dto;
    }
    
    public List<ProvinceVehicleDTO> getProvinceVehicleCounts() {
        List<Object[]> results = vehicleRepository.countVehiclesByProvince();
        List<Province> allProvinces = provinceRepository.findAll();
        
        Map<String, Province> provinceMap = allProvinces.stream()
            .collect(Collectors.toMap(Province::getProvinceCode, p -> p));
        
        Map<String, Long> vehicleCountMap = results.stream()
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> ((Number) row[1]).longValue()
            ));
        
        List<ProvinceVehicleDTO> dtos = new ArrayList<>();
        
        for (Province province : allProvinces) {
            ProvinceVehicleDTO dto = new ProvinceVehicleDTO();
            dto.setProvinceCode(province.getProvinceCode());
            dto.setProvinceName(province.getProvinceName());
            dto.setCenterLng(province.getCenterLng());
            dto.setCenterLat(province.getCenterLat());
            dto.setVehicleCount(vehicleCountMap.getOrDefault(province.getProvinceCode(), 0L));
            dtos.add(dto);
        }
        
        return dtos;
    }
    
    public List<RouteLineDTO> getActiveRouteLines() {
        List<VehicleRoute> activeRoutes = vehicleRouteRepository.findAllActiveRoutes();
        
        List<Long> vehicleIds = activeRoutes.stream()
            .map(VehicleRoute::getVehicleId)
            .collect(Collectors.toList());
        
        List<Province> allProvinces = provinceRepository.findAll();
        Map<String, Province> provinceMap = allProvinces.stream()
            .collect(Collectors.toMap(Province::getProvinceCode, p -> p));
        
        List<RouteLineDTO> dtos = new ArrayList<>();
        
        for (VehicleRoute route : activeRoutes) {
            RouteLineDTO dto = new RouteLineDTO();
            dto.setRouteId(route.getId());
            dto.setVehicleId(route.getVehicleId());
            dto.setStatus(route.getStatus());
            dto.setTotalDistance(route.getTotalDistance());
            
            Province startProvince = provinceMap.get(route.getStartProvinceCode());
            if (startProvince != null) {
                dto.setStartProvinceCode(startProvince.getProvinceCode());
                dto.setStartProvinceName(startProvince.getProvinceName());
                dto.setStartLng(startProvince.getCenterLng());
                dto.setStartLat(startProvince.getCenterLat());
            }
            
            Province endProvince = provinceMap.get(route.getEndProvinceCode());
            if (endProvince != null) {
                dto.setEndProvinceCode(endProvince.getProvinceCode());
                dto.setEndProvinceName(endProvince.getProvinceName());
                dto.setEndLng(endProvince.getCenterLng());
                dto.setEndLat(endProvince.getCenterLat());
            }
            
            dtos.add(dto);
        }
        
        return dtos;
    }
    
    public Map<String, Object> getFaultRateData() {
        Map<String, Object> result = new HashMap<>();
        
        long total = vehicleStatusRepository.count();
        long running = vehicleStatusRepository.countRunning();
        long maintenance = vehicleStatusRepository.countMaintenance();
        long fault = vehicleStatusRepository.countFault();
        
        List<Map<String, Object>> pieData = new ArrayList<>();
        
        Map<String, Object> runningItem = new HashMap<>();
        runningItem.put("name", "运行中");
        runningItem.put("value", running);
        pieData.add(runningItem);
        
        Map<String, Object> maintenanceItem = new HashMap<>();
        maintenanceItem.put("name", "维护中");
        maintenanceItem.put("value", maintenance);
        pieData.add(maintenanceItem);
        
        Map<String, Object> faultItem = new HashMap<>();
        faultItem.put("name", "故障");
        faultItem.put("value", fault);
        pieData.add(faultItem);
        
        result.put("total", total);
        result.put("running", running);
        result.put("maintenance", maintenance);
        result.put("fault", fault);
        result.put("pieData", pieData);
        
        Double totalMileage = vehicleRepository.sumTotalMileage();
        result.put("totalMileage", totalMileage != null ? totalMileage : 0.0);
        
        return result;
    }
}
