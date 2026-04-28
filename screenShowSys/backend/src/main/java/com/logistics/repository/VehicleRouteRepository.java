package com.logistics.repository;

import com.logistics.entity.VehicleRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRouteRepository extends JpaRepository<VehicleRoute, Long> {
    
    List<VehicleRoute> findByStatus(Integer status);
    
    List<VehicleRoute> findByVehicleId(Long vehicleId);
    
    Optional<VehicleRoute> findByVehicleIdAndStatus(Long vehicleId, Integer status);
    
    List<VehicleRoute> findByStartProvinceCodeOrEndProvinceCode(String startProvinceCode, String endProvinceCode);
    
    @Query("SELECT vr FROM VehicleRoute vr WHERE vr.status = :status AND (vr.startProvinceCode = :provinceCode OR vr.endProvinceCode = :provinceCode)")
    List<VehicleRoute> findActiveRoutesByProvince(@Param("status") Integer status, @Param("provinceCode") String provinceCode);
    
    @Query("SELECT vr FROM VehicleRoute vr WHERE vr.status = 1")
    List<VehicleRoute> findAllActiveRoutes();
    
    @Query("SELECT COUNT(vr) FROM VehicleRoute vr WHERE vr.status = 1")
    long countActiveRoutes();
}
