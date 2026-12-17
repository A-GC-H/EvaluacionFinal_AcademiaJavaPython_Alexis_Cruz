package com.axity.vehiclerental.repository;

import com.axity.vehiclerental.entity.Vehicle;
import com.axity.vehiclerental.entity.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatus(VehicleStatus status);
    boolean existsByLicensePlate(String licensePlate);
    long countByStatus(VehicleStatus status);
}
