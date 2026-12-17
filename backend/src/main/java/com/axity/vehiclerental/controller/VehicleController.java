package com.axity.vehiclerental.controller;

import com.axity.vehiclerental.dto.VehicleRequest;
import com.axity.vehiclerental.dto.VehicleResponse;
import com.axity.vehiclerental.dto.VehicleStatusUpdateRequest;
import com.axity.vehiclerental.entity.VehicleCategory;
import com.axity.vehiclerental.entity.VehicleStatus;
import com.axity.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> findAll(@RequestParam(required = false) VehicleStatus status) {
        return ResponseEntity.ok(vehicleService.findAll(status));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<VehicleCategory>> findCategories() {
        return ResponseEntity.ok(vehicleService.findAllCategories());
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.ok(vehicleService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<VehicleResponse> updateStatus(@PathVariable Long id,
                                                        @Valid @RequestBody VehicleStatusUpdateRequest request) {
        return ResponseEntity.ok(vehicleService.updateStatus(id, request));
    }
}
