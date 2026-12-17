package com.axity.vehiclerental.controller;

import com.axity.vehiclerental.dto.RentalResponse;
import com.axity.vehiclerental.dto.VehicleAvailabilityReportResponse;
import com.axity.vehiclerental.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/rentals-completed")
    public ResponseEntity<List<RentalResponse>> completedRentals() {
        return ResponseEntity.ok(reportService.getCompletedRentals());
    }

    @GetMapping("/rentals-active")
    public ResponseEntity<List<RentalResponse>> activeRentals() {
        return ResponseEntity.ok(reportService.getActiveRentals());
    }

    @GetMapping("/vehicle-availability")
    public ResponseEntity<VehicleAvailabilityReportResponse> vehicleAvailability() {
        return ResponseEntity.ok(reportService.getVehicleAvailability());
    }
}
