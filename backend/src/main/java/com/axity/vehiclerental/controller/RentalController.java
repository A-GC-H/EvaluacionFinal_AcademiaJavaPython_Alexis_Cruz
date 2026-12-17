package com.axity.vehiclerental.controller;

import com.axity.vehiclerental.dto.CreateRentalRequest;
import com.axity.vehiclerental.dto.RentalResponse;
import com.axity.vehiclerental.dto.ReturnRentalRequest;
import com.axity.vehiclerental.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    public ResponseEntity<List<RentalResponse>> findAll() {
        return ResponseEntity.ok(rentalService.findAll());
    }

    @PostMapping
    public ResponseEntity<RentalResponse> create(@Valid @RequestBody CreateRentalRequest request,
                                                 Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rentalService.createRental(request, authentication.getName()));
    }

    @PatchMapping("/{id}/return")
    public ResponseEntity<RentalResponse> returnVehicle(@PathVariable Long id,
                                                        @Valid @RequestBody ReturnRentalRequest request) {
        return ResponseEntity.ok(rentalService.returnVehicle(id, request));
    }
}
