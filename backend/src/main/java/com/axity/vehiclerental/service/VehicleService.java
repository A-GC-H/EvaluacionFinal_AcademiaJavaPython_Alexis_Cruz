package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.VehicleRequest;
import com.axity.vehiclerental.dto.VehicleResponse;
import com.axity.vehiclerental.dto.VehicleStatusUpdateRequest;
import com.axity.vehiclerental.entity.Vehicle;
import com.axity.vehiclerental.entity.VehicleCategory;
import com.axity.vehiclerental.entity.VehicleStatus;
import com.axity.vehiclerental.exception.BusinessException;
import com.axity.vehiclerental.exception.ResourceNotFoundException;
import com.axity.vehiclerental.repository.VehicleCategoryRepository;
import com.axity.vehiclerental.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<VehicleResponse> findAll(VehicleStatus status) {
        List<Vehicle> list = (status != null) ? vehicleRepository.findByStatus(status) : vehicleRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleCategory> findAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (vehicleRepository.existsByLicensePlate(request.licensePlate())) {
            throw new BusinessException("Ya existe un vehículo con la placa: " + request.licensePlate());
        }

        VehicleCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada."));

        Vehicle vehicle = Vehicle.builder()
                .category(category)
                .licensePlate(request.licensePlate().toUpperCase())
                .brand(request.brand())
                .model(request.model())
                .year(request.year())
                .color(request.color())
                .dailyRate(request.dailyRate())
                .status(request.status() != null ? request.status() : VehicleStatus.AVAILABLE)
                .conditionNotes(request.conditionNotes())
                .build();

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado."));

        VehicleCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada."));

        vehicle.setCategory(category);
        vehicle.setLicensePlate(request.licensePlate().toUpperCase());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setColor(request.color());
        vehicle.setDailyRate(request.dailyRate());
        if (request.status() != null) {
            vehicle.setStatus(request.status());
        }
        vehicle.setConditionNotes(request.conditionNotes());

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleResponse updateStatus(Long id, VehicleStatusUpdateRequest request) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado."));

        if (vehicle.getStatus() == VehicleStatus.RENTED && request.status() != VehicleStatus.RENTED) {
            throw new BusinessException("Un vehículo rentado debe liberarse mediante el proceso de devolución.");
        }

        vehicle.setStatus(request.status());
        if (request.conditionNotes() != null) {
            vehicle.setConditionNotes(request.conditionNotes());
        }
        return toResponse(vehicleRepository.save(vehicle));
    }

    public VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(
                v.getId(),
                v.getCategory().getId(),
                v.getCategory().getName(),
                v.getLicensePlate(),
                v.getBrand(),
                v.getModel(),
                v.getYear(),
                v.getColor(),
                v.getDailyRate(),
                v.getStatus(),
                v.getConditionNotes()
        );
    }
}
