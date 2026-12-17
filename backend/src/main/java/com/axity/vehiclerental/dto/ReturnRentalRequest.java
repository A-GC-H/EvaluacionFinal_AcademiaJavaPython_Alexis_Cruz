package com.axity.vehiclerental.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ReturnRentalRequest(
        LocalDate actualReturnDate,
        @NotBlank(message = "Las observaciones de devolución son obligatorias") String returnVehicleCondition,
        boolean hasMechanicalIssues
) {}
