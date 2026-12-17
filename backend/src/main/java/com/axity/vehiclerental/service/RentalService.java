package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.CreateRentalRequest;
import com.axity.vehiclerental.dto.RentalResponse;
import com.axity.vehiclerental.dto.ReturnRentalRequest;
import com.axity.vehiclerental.entity.*;
import com.axity.vehiclerental.exception.BusinessException;
import com.axity.vehiclerental.exception.ResourceNotFoundException;
import com.axity.vehiclerental.repository.CustomerRepository;
import com.axity.vehiclerental.repository.EmployeeRepository;
import com.axity.vehiclerental.repository.RentalRepository;
import com.axity.vehiclerental.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<RentalResponse> findAll() {
        return rentalRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public RentalResponse createRental(CreateRentalRequest request, String employeeNumber) {
        if (request.expectedEndDate().isBefore(request.startDate())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehículo no encontrado."));

        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new BusinessException("El vehículo presenta fallas mecánicas y no está disponible.");
        }
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new BusinessException("El vehículo ya se encuentra rentado.");
        }

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado."));

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado."));

        long days = Math.max(1, ChronoUnit.DAYS.between(request.startDate(), request.expectedEndDate()));
        BigDecimal total = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);

        String initialCondition = (request.initialVehicleCondition() != null && !request.initialVehicleCondition().isBlank())
                ? request.initialVehicleCondition()
                : (vehicle.getConditionNotes() != null ? vehicle.getConditionNotes() : "Sin observaciones");

        Rental rental = Rental.builder()
                .customer(customer)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(request.startDate())
                .expectedEndDate(request.expectedEndDate())
                .dailyRateApplied(vehicle.getDailyRate())
                .totalAmount(total)
                .status(RentalStatus.ACTIVE)
                .initialVehicleCondition(initialCondition)
                .build();

        return toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse returnVehicle(Long rentalId, ReturnRentalRequest request) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada."));

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessException("Esta renta ya fue finalizada o cancelada.");
        }

        LocalDate returnDate = request.actualReturnDate() != null ? request.actualReturnDate() : LocalDate.now();
        long days = Math.max(1, ChronoUnit.DAYS.between(rental.getStartDate(), returnDate));
        BigDecimal finalTotal = rental.getDailyRateApplied().multiply(BigDecimal.valueOf(days));

        rental.setActualReturnDate(returnDate);
        rental.setTotalAmount(finalTotal);
        rental.setReturnVehicleCondition(request.returnVehicleCondition());
        rental.setStatus(RentalStatus.COMPLETED);

        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(request.hasMechanicalIssues() ? VehicleStatus.MAINTENANCE : VehicleStatus.AVAILABLE);
        vehicle.setConditionNotes(request.returnVehicleCondition());
        vehicleRepository.save(vehicle);

        return toResponse(rentalRepository.save(rental));
    }

    public RentalResponse toResponse(Rental r) {
        return new RentalResponse(
                r.getId(),
                r.getCustomer().getId(),
                r.getCustomer().getFullName(),
                r.getVehicle().getId(),
                r.getVehicle().getBrand() + " " + r.getVehicle().getModel() + " (" + r.getVehicle().getYear() + ")",
                r.getVehicle().getLicensePlate(),
                r.getEmployee().getEmployeeNumber(),
                r.getStartDate(),
                r.getExpectedEndDate(),
                r.getActualReturnDate(),
                r.getDailyRateApplied(),
                r.getTotalAmount(),
                r.getStatus(),
                r.getInitialVehicleCondition(),
                r.getReturnVehicleCondition()
        );
    }
}
