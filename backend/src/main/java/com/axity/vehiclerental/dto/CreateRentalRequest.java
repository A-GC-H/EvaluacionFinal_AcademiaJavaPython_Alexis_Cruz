package com.axity.vehiclerental.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateRentalRequest(
        @NotNull(message = "El cliente es obligatorio") Long customerId,
        @NotNull(message = "El vehículo es obligatorio") Long vehicleId,
        @NotNull(message = "La fecha de inicio es obligatoria") LocalDate startDate,
        @NotNull(message = "La fecha de fin estimada es obligatoria") LocalDate expectedEndDate,
        String initialVehicleCondition
) {}
