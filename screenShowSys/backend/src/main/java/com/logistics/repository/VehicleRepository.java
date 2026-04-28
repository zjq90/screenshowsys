package com.logistics.repository;

import com.logistics.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
    Optional<Vehicle> findByVehicleNo(String vehicleNo);
    
    List<Vehicle> findByCurrentProvinceCode(String provinceCode);
    
    @Query("SELECT COUNT(v) FROM Vehicle v")
    long countTotalVehicles();
    
    @Query("SELECT COUNT(DISTINCT v) FROM Vehicle v JOIN VehicleStatus vs ON v.id = vs.vehicleId WHERE vs.status = 1")
    long countRunningVehicles();
    
    @Query("SELECT COUNT(DISTINCT v) FROM Vehicle v JOIN VehicleStatus vs ON v.id = vs.vehicleId WHERE vs.status = 2")
    long countMaintenanceVehicles();
    
    @Query("SELECT COUNT(DISTINCT v) FROM Vehicle v JOIN VehicleStatus vs ON v.id = vs.vehicleId WHERE vs.status = 3")
    long countFaultVehicles();
    
    @Query("SELECT v.currentProvinceCode, COUNT(v) FROM Vehicle v GROUP BY v.currentProvinceCode")
    List<Object[]> countVehiclesByProvince();
    
    @Query("SELECT SUM(v.totalMileage) FROM Vehicle v")
    Double sumTotalMileage();
}
