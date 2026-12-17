package com.axity.vehiclerental.dto;

import com.axity.vehiclerental.entity.VehicleStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record VehicleRequest(
        @NotNull(message = "La categoría es obligatoria") Long categoryId,
        @NotBlank(message = "La placa es obligatoria") String licensePlate,
        @NotBlank(message = "La marca es obligatoria") String brand,
        @NotBlank(message = "El modelo es obligatorio") String model,
        @NotNull @Min(1990) @Max(2030) Integer year,
        @NotBlank(message = "El color es obligatorio") String color,
        @NotNull @DecimalMin("0.01") BigDecimal dailyRate,
        VehicleStatus status,
        String conditionNotes
) {}
