package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.RentalResponse;
import com.axity.vehiclerental.dto.VehicleAvailabilityReportResponse;
import com.axity.vehiclerental.dto.VehicleResponse;
import com.axity.vehiclerental.entity.RentalStatus;
import com.axity.vehiclerental.entity.VehicleStatus;
import com.axity.vehiclerental.repository.RentalRepository;
import com.axity.vehiclerental.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final RentalService rentalService;
    private final VehicleService vehicleService;

    @Transactional(readOnly = true)
    public List<RentalResponse> getCompletedRentals() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.COMPLETED)
                .stream()
                .map(rentalService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RentalResponse> getActiveRentals() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.ACTIVE)
                .stream()
                .map(rentalService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleAvailabilityReportResponse getVehicleAvailability() {
        List<VehicleResponse> all = vehicleRepository.findAll().stream()
                .map(vehicleService::toResponse)
                .toList();
        List<VehicleResponse> available = all.stream()
                .filter(v -> v.status() == VehicleStatus.AVAILABLE)
                .toList();

        return new VehicleAvailabilityReportResponse(
                all.size(),
                vehicleRepository.countByStatus(VehicleStatus.AVAILABLE),
                vehicleRepository.countByStatus(VehicleStatus.RENTED),
                vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE),
                available,
                all
        );
    }
}
