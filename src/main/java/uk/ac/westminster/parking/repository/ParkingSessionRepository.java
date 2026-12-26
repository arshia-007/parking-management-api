package uk.ac.westminster.parking.repository;

import uk.ac.westminster.parking.model.ParkingSession;

import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends CrudStore<ParkingSession, Long> {

    List<ParkingSession> findBySpaceId(Long spaceId);

    List<ParkingSession> findByVehicleId(Long vehicleId);

    Optional<ParkingSession> findActiveBySpaceId(Long spaceId);

    Optional<ParkingSession> findActiveByVehicleId(Long vehicleId);
}
