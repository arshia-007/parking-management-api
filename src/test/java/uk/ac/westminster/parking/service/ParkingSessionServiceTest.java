package uk.ac.westminster.parking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.parking.dto.ParkingSummaryResponse;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.EvChargingSpace;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.model.StandardSpace;
import uk.ac.westminster.parking.model.Vehicle;
import uk.ac.westminster.parking.repository.ParkingSessionRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSessionServiceTest {

    @Mock
    private ParkingSessionRepository sessionRepository;
    @Mock
    private SpaceRepository spaceRepository;
    @Mock
    private VehicleRepository vehicleRepository;

    private ParkingSessionService service;

    @BeforeEach
    void setUp() {
        PricingRule tieredRule = new TieredHourlyPricing(2, 5, 0.80, 0.60, 1);
        service = new ParkingSessionService(sessionRepository, spaceRepository, vehicleRepository, tieredRule);
    }

    @Test
    void startSessionMarksSpaceOccupiedAndSavesActiveSession() {
        Space space = new StandardSpace(1L, 1L, "M-A01", 5.00, false, true);
        Vehicle vehicle = new Vehicle(10L, "AB12 CDE", "Arshia", "SEDAN", false);
        LocalDateTime start = LocalDateTime.of(2026, 12, 23, 10, 0);

        when(spaceRepository.findById(1L)).thenReturn(Optional.of(space));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(sessionRepository.findActiveBySpaceId(1L)).thenReturn(Optional.empty());
        when(sessionRepository.findActiveByVehicleId(10L)).thenReturn(Optional.empty());
        when(sessionRepository.save(any(ParkingSession.class))).thenAnswer(inv -> {
            ParkingSession saved = inv.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        ParkingSession result = service.startSession(1L, 10L, start);

        assertEquals(99L, result.getId());
        assertTrue(result.isActive());
        assertTrue(space.isOccupied());
        verify(spaceRepository).save(space);
    }

    @Test
    void startSessionThrowsNotFoundWhenSpaceMissing() {
        when(spaceRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.startSession(404L, 1L, LocalDateTime.of(2026, 12, 23, 10, 0)));
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void startSessionRejectsOccupiedSpace() {
        Space occupied = new StandardSpace(1L, 1L, "M-A01", 5.00, true, true);
        Vehicle vehicle = new Vehicle(10L, "AB12 CDE", "Arshia", "SEDAN", false);

        when(spaceRepository.findById(1L)).thenReturn(Optional.of(occupied));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));

        assertThrows(ConflictException.class,
                () -> service.startSession(1L, 10L, LocalDateTime.of(2026, 12, 23, 10, 0)));
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void startSessionRejectsVehicleWithExistingActiveSession() {
        Space freeSpace = new StandardSpace(2L, 1L, "M-A02", 5.00, false, false);
        Vehicle vehicle = new Vehicle(10L, "AB12 CDE", "Arshia", "SEDAN", false);
        ParkingSession active = new ParkingSession(5L, 1L, 10L,
                LocalDateTime.of(2026, 12, 23, 9, 0), null, 0, 0, 0, true);

        when(spaceRepository.findById(2L)).thenReturn(Optional.of(freeSpace));
        when(vehicleRepository.findById(10L)).thenReturn(Optional.of(vehicle));
        when(sessionRepository.findActiveBySpaceId(2L)).thenReturn(Optional.empty());
        when(sessionRepository.findActiveByVehicleId(10L)).thenReturn(Optional.of(active));

        assertThrows(ConflictException.class,
                () -> service.startSession(2L, 10L, LocalDateTime.of(2026, 12, 23, 10, 0)));
    }

    @Test
    void endSessionAppliesTieredPricingAndFreesSpace() {
        Space evSpace = new EvChargingSpace(5L, 4L, "P-E01", 6.50, true, 7.4, 1.50);
        ParkingSession session = new ParkingSession(12L, 5L, 2L,
                LocalDateTime.of(2026, 12, 23, 8, 0), null, 0, 0, 0, true);

        when(sessionRepository.findById(12L)).thenReturn(Optional.of(session));
        when(spaceRepository.findById(5L)).thenReturn(Optional.of(evSpace));
        when(sessionRepository.save(any(ParkingSession.class))).thenAnswer(inv -> inv.getArgument(0));

        ParkingSession ended = service.endSession(12L, LocalDateTime.of(2026, 12, 23, 14, 0));

        assertFalse(ended.isActive());
        assertFalse(evSpace.isOccupied());
        assertEquals(6, ended.getBillableHours());
        assertEquals(48.00, ended.getBaseCharge());
        assertEquals(40.00, ended.getTotalCharge());
        verify(spaceRepository).save(evSpace);
    }

    @Test
    void endSessionRejectsEndTimeBeforeStartTime() {
        ParkingSession session = new ParkingSession(12L, 5L, 2L,
                LocalDateTime.of(2026, 12, 23, 12, 0), null, 0, 0, 0, true);
        when(sessionRepository.findById(12L)).thenReturn(Optional.of(session));

        assertThrows(BadRequestException.class,
                () -> service.endSession(12L, LocalDateTime.of(2026, 12, 23, 11, 0)));
    }

    @Test
    void endSessionRejectsAlreadyCompletedSession() {
        ParkingSession completed = new ParkingSession(12L, 5L, 2L,
                LocalDateTime.of(2026, 12, 23, 8, 0),
                LocalDateTime.of(2026, 12, 23, 10, 0), 2, 16.0, 16.0, false);
        when(sessionRepository.findById(12L)).thenReturn(Optional.of(completed));

        assertThrows(ConflictException.class,
                () -> service.endSession(12L, LocalDateTime.of(2026, 12, 23, 11, 0)));
    }

    @Test
    void getSummaryAggregatesCountsAndRevenueBySpaceType() {
        Space standard = new StandardSpace(1L, 1L, "A1", 5.0, false, true);
        Space ev = new EvChargingSpace(2L, 1L, "E1", 6.5, true, 7.4, 1.5);
        List<ParkingSession> sessions = List.of(
                new ParkingSession(1L, 1L, 1L, LocalDateTime.now().minusHours(2), LocalDateTime.now(), 2, 10.0, 10.0, false),
                new ParkingSession(2L, 2L, 2L, LocalDateTime.now().minusHours(6), LocalDateTime.now(), 6, 48.0, 40.0, false),
                new ParkingSession(3L, 2L, 3L, LocalDateTime.now().minusHours(1), null, 0, 0.0, 0.0, true)
        );

        when(sessionRepository.findAll()).thenReturn(sessions);
        when(spaceRepository.findAll()).thenReturn(List.of(standard, ev));

        ParkingSummaryResponse summary = service.getSummary();

        assertEquals(3, summary.totalSessions());
        assertEquals(1, summary.activeSessions());
        assertEquals(2, summary.completedSessions());
        assertEquals(50.00, summary.totalRevenue());
        assertEquals(25.00, summary.averageSessionCharge());
        assertEquals(10.00, summary.revenueBySpaceType().get("STANDARD"));
        assertEquals(40.00, summary.revenueBySpaceType().get("EV_CHARGING"));
    }
}
