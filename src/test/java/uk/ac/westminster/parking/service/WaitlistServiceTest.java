package uk.ac.westminster.parking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.parking.dto.WaitlistRequest;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.model.StandardSpace;
import uk.ac.westminster.parking.model.WaitlistEntry;
import uk.ac.westminster.parking.repository.CarParkRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;
import uk.ac.westminster.parking.repository.WaitlistRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WaitlistServiceTest {

    @Mock
    private WaitlistRepository waitlistRepository;
    @Mock
    private CarParkRepository carParkRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private SpaceRepository spaceRepository;

    private WaitlistService service;

    @BeforeEach
    void setUp() {
        service = new WaitlistService(waitlistRepository, carParkRepository, vehicleRepository, spaceRepository);
    }

    @Test
    void joinAddsNewWaitlistEntry() {
        when(carParkRepository.existsById(1L)).thenReturn(true);
        when(vehicleRepository.existsById(3L)).thenReturn(true);
        when(waitlistRepository.findByCarParkId(1L)).thenReturn(List.of());
        when(waitlistRepository.save(any(WaitlistEntry.class))).thenAnswer(inv -> {
            WaitlistEntry saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        WaitlistEntry result = service.join(new WaitlistRequest(1L, 3L, "standard"));

        assertEquals(10L, result.getId());
        assertEquals("STANDARD", result.getPreferredSpaceType());
    }

    @Test
    void joinRejectsInvalidSpaceType() {
        assertThrows(BadRequestException.class,
                () -> service.join(new WaitlistRequest(1L, 3L, "VIP")));
    }

    @Test
    void joinRejectsDuplicateActiveVehicleWaitlistEntry() {
        WaitlistEntry existing = new WaitlistEntry(1L, 1L, 3L, "STANDARD", LocalDateTime.now(), false, null);
        when(carParkRepository.existsById(1L)).thenReturn(true);
        when(vehicleRepository.existsById(3L)).thenReturn(true);
        when(waitlistRepository.findByCarParkId(1L)).thenReturn(List.of(existing));

        assertThrows(ConflictException.class,
                () -> service.join(new WaitlistRequest(1L, 3L, "STANDARD")));
    }

    @Test
    void fulfilAllocatesMatchingAvailableSpace() {
        WaitlistEntry entry = new WaitlistEntry(1L, 1L, 3L, "STANDARD", LocalDateTime.now(), false, null);
        StandardSpace available = new StandardSpace(2L, 1L, "M-A02", 5.0, false, false);

        when(waitlistRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(spaceRepository.findByCarParkId(1L)).thenReturn(List.of(available));
        when(waitlistRepository.save(any(WaitlistEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        WaitlistEntry fulfilled = service.fulfil(1L);

        assertTrue(fulfilled.isFulfilled());
        assertEquals(2L, fulfilled.getAllocatedSpaceId());
    }

    @Test
    void fulfilThrowsConflictWhenNoMatchingSpaceAvailable() {
        WaitlistEntry entry = new WaitlistEntry(1L, 1L, 3L, "STANDARD", LocalDateTime.now(), false, null);
        StandardSpace occupied = new StandardSpace(1L, 1L, "M-A01", 5.0, true, true);

        when(waitlistRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(spaceRepository.findByCarParkId(1L)).thenReturn(List.of(occupied));

        assertThrows(ConflictException.class, () -> service.fulfil(1L));
    }
}
