package com.axity.vehiclerental.dto;

import com.axity.vehiclerental.entity.RentalStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(
        Long id,
        Long customerId,
        String customerName,
        Long vehicleId,
        String vehicleDescription,
        String licensePlate,
        String employeeNumber,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate actualReturnDate,
        BigDecimal dailyRateApplied,
        BigDecimal totalAmount,
        RentalStatus status,
        String initialVehicleCondition,
        String returnVehicleCondition
) {}
