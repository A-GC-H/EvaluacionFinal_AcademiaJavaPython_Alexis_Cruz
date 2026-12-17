package com.axity.vehiclerental.dto;

import com.axity.vehiclerental.entity.VehicleStatus;
import java.math.BigDecimal;

public record VehicleResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String licensePlate,
        String brand,
        String model,
        Integer year,
        String color,
        BigDecimal dailyRate,
        VehicleStatus status,
        String conditionNotes
) {}
