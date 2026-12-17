package com.axity.vehiclerental.dto;

public record LoginResponse(
        String token,
        String employeeNumber,
        String fullName,
        String role
) {}
