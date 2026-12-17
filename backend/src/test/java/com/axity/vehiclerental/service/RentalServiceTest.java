package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.CreateRentalRequest;
import com.axity.vehiclerental.dto.RentalResponse;
import com.axity.vehiclerental.dto.ReturnRentalRequest;
import com.axity.vehiclerental.entity.*;
import com.axity.vehiclerental.exception.BusinessException;
import com.axity.vehiclerental.repository.CustomerRepository;
import com.axity.vehiclerental.repository.EmployeeRepository;
import com.axity.vehiclerental.repository.RentalRepository;
import com.axity.vehiclerental.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock private RentalRepository rentalRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private EmployeeRepository employeeRepository;

    @InjectMocks private RentalService rentalService;

    @Test
    void shouldRejectRentalWhenVehicleIsInMaintenance() {
        Vehicle brokenCar = Vehicle.builder()
                .id(1L)
                .status(VehicleStatus.MAINTENANCE)
                .build();

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(brokenCar));

        CreateRentalRequest request = new CreateRentalRequest(
                1L, 1L, LocalDate.now(), LocalDate.now().plusDays(2), "Con detalles"
        );

        assertThrows(BusinessException.class,
                () -> rentalService.createRental(request, "EMP-001"));

        verify(rentalRepository, never()).save(any());
    }

    @Test
    void shouldRejectRentalWhenEndDateIsBeforeStartDate() {
        CreateRentalRequest request = new CreateRentalRequest(
                1L, 1L, LocalDate.now().plusDays(3), LocalDate.now(), "OK"
        );

        assertThrows(BusinessException.class,
                () -> rentalService.createRental(request, "EMP-001"));
    }

    @Test
    void shouldSetVehicleToMaintenanceWhenReturnedWithMechanicalIssues() {
        Vehicle vehicle = Vehicle.builder()
                .id(2L)
                .brand("Nissan")
                .model("March")
                .year(2024)
                .licensePlate("ABC-101")
                .status(VehicleStatus.RENTED)
                .build();

        Customer customer = Customer.builder().id(1L).fullName("Juan Pérez").build();
        Employee employee = Employee.builder().id(1L).employeeNumber("EMP-001").build();

        Rental activeRental = Rental.builder()
                .id(10L)
                .customer(customer)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(LocalDate.now().minusDays(2))
                .expectedEndDate(LocalDate.now())
                .dailyRateApplied(new BigDecimal("550.00"))
                .status(RentalStatus.ACTIVE)
                .initialVehicleCondition("OK")
                .build();

        when(rentalRepository.findById(10L)).thenReturn(Optional.of(activeRental));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArgument(0));

        ReturnRentalRequest req = new ReturnRentalRequest(LocalDate.now(), "Ruido en frenos", true);
        RentalResponse response = rentalService.returnVehicle(10L, req);

        assertEquals(RentalStatus.COMPLETED, response.status());
        assertEquals(VehicleStatus.MAINTENANCE, vehicle.getStatus());
        assertEquals(new BigDecimal("1100.00"), response.totalAmount());
        verify(vehicleRepository).save(vehicle);
    }
}
