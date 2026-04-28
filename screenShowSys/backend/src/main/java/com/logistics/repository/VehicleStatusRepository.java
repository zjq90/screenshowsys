package com.logistics.repository;

import com.logistics.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface VehicleStatusRepository extends JpaRepository<VehicleStatus, Long> {
    
    Optional<VehicleStatus> findByVehicleId(Long vehicleId);
    
    @Query("SELECT COUNT(vs) FROM VehicleStatus vs WHERE vs.status = 1")
    long countRunning();
    
    @Query("SELECT COUNT(vs) FROM VehicleStatus vs WHERE vs.status = 2")
    long countMaintenance();
    
    @Query("SELECT COUNT(vs) FROM VehicleStatus vs WHERE vs.status = 3")
    long countFault();
    
    List<VehicleStatus> findByStatus(Integer status);
}
