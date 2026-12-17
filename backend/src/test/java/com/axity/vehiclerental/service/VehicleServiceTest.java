package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.VehicleStatusUpdateRequest;
import com.axity.vehiclerental.entity.Vehicle;
import com.axity.vehiclerental.entity.VehicleStatus;
import com.axity.vehiclerental.exception.BusinessException;
import com.axity.vehiclerental.repository.VehicleCategoryRepository;
import com.axity.vehiclerental.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock private VehicleRepository vehicleRepository;
    @Mock private VehicleCategoryRepository categoryRepository;
    @InjectMocks private VehicleService vehicleService;

    @Test
    void shouldNotAllowManualReleaseOfRentedVehicle() {
        Vehicle rented = Vehicle.builder().id(1L).status(VehicleStatus.RENTED).build();
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(rented));

        VehicleStatusUpdateRequest req = new VehicleStatusUpdateRequest(VehicleStatus.AVAILABLE, "Intento manual");

        assertThrows(BusinessException.class, () -> vehicleService.updateStatus(1L, req));
    }
}
