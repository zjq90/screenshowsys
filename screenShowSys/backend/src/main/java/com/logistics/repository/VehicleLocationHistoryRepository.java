package com.logistics.repository;

import com.logistics.entity.VehicleLocationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VehicleLocationHistoryRepository extends JpaRepository<VehicleLocationHistory, Long> {
    
    List<VehicleLocationHistory> findByVehicleIdOrderByRecordTimeAsc(Long vehicleId);
    
    List<VehicleLocationHistory> findByVehicleIdAndRecordTimeBetweenOrderByRecordTimeAsc(
        Long vehicleId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT vlh FROM VehicleLocationHistory vlh WHERE vlh.vehicleId = :vehicleId ORDER BY vlh.recordTime DESC")
    List<VehicleLocationHistory> findLatestByVehicleId(@Param("vehicleId") Long vehicleId);
    
    @Query("SELECT vlh FROM VehicleLocationHistory vlh WHERE vlh.vehicleId = :vehicleId ORDER BY vlh.recordTime DESC")
    List<VehicleLocationHistory> findTopNByVehicleId(@Param("vehicleId") Long vehicleId, org.springframework.data.domain.Pageable pageable);
}
