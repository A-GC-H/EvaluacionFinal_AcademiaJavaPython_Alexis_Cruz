package com.axity.vehiclerental.dto;

import java.util.List;

public record VehicleAvailabilityReportResponse(
        long totalVehicles,
        long availableCount,
        long rentedCount,
        long maintenanceCount,
        List<VehicleResponse> availableVehicles,
        List<VehicleResponse> allVehicles
) {}
