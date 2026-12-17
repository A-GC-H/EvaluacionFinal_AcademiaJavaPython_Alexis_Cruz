package com.axity.vehiclerental.dto;

import com.axity.vehiclerental.entity.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record VehicleStatusUpdateRequest(
        @NotNull(message = "El estado es obligatorio") VehicleStatus status,
        String conditionNotes
) {}
