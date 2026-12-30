package uk.ac.westminster.parking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.parking.model.Vehicle;
import uk.ac.westminster.parking.repository.ParkingSessionRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private ParkingSessionRepository sessionRepository;

    private VehicleService service;

    @BeforeEach
    void setUp() {
        service = new VehicleService(vehicleRepository, sessionRepository);
        when(vehicleRepository.findAll()).thenReturn(List.of(
                new Vehicle(1L, "EV73 XYZ", "Daniel", "SUV", true),
                new Vehicle(2L, "LD24 ABC", "Maya", "HATCHBACK", false)
        ));
    }

    @Test
    void findAllReturnsAllVehiclesWhenFilterIsNull() {
        assertEquals(2, service.findAll(null).size());
    }

    @Test
    void findAllFiltersOnlyElectricVehicles() {
        List<Vehicle> result = service.findAll(true);
        assertEquals(1, result.size());
        assertEquals("EV73 XYZ", result.get(0).getRegistrationPlate());
    }

    @Test
    void findAllFiltersOnlyNonElectricVehicles() {
        List<Vehicle> result = service.findAll(false);
        assertEquals(1, result.size());
        assertEquals("LD24 ABC", result.get(0).getRegistrationPlate());
    }
}