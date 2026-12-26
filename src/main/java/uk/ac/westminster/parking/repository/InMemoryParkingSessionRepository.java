package uk.ac.westminster.parking.repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.parking.model.ParkingSession;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryParkingSessionRepository implements ParkingSessionRepository {

    private final Map<Long, ParkingSession> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public InMemoryParkingSessionRepository() {
        // 3 completed sessions (consistent with tiered hourly pricing)
        save(new ParkingSession(
                null, 2L, 3L,
                LocalDateTime.of(2026, 12, 20, 9, 0),
                LocalDateTime.of(2026, 12, 20, 11, 0),
                2, 10.00, 10.00, false
        ));
        save(new ParkingSession(
                null, 3L, 4L,
                LocalDateTime.of(2026, 12, 21, 10, 0),
                LocalDateTime.of(2026, 12, 21, 14, 0),
                4, 16.00, 14.40, false
        ));
        save(new ParkingSession(
                null, 6L, 5L,
                LocalDateTime.of(2026, 12, 22, 8, 0),
                LocalDateTime.of(2026, 12, 22, 14, 0),
                6, 48.00, 40.00, false
        ));

        // 2 active sessions matching occupied spaces 1 and 5
        save(new ParkingSession(
                null, 1L, 1L,
                LocalDateTime.of(2026, 12, 23, 9, 30),
                null,
                0, 0.00, 0.00, true
        ));
        save(new ParkingSession(
                null, 5L, 2L,
                LocalDateTime.of(2026, 12, 23, 11, 0),
                null,
                0, 0.00, 0.00, true
        ));
    }

    @Override
    public List<ParkingSession> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(ParkingSession::getId))
                .toList();
    }

    @Override
    public Optional<ParkingSession> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<ParkingSession> findBySpaceId(Long spaceId) {
        return store.values().stream()
                .filter(s -> s.getSpaceId().equals(spaceId))
                .sorted(Comparator.comparing(ParkingSession::getId))
                .toList();
    }

    @Override
    public List<ParkingSession> findByVehicleId(Long vehicleId) {
        return store.values().stream()
                .filter(s -> s.getVehicleId().equals(vehicleId))
                .sorted(Comparator.comparing(ParkingSession::getId))
                .toList();
    }

    @Override
    public Optional<ParkingSession> findActiveBySpaceId(Long spaceId) {
        return store.values().stream()
                .filter(s -> s.isActive() && s.getSpaceId().equals(spaceId))
                .findFirst();
    }

    @Override
    public Optional<ParkingSession> findActiveByVehicleId(Long vehicleId) {
        return store.values().stream()
                .filter(s -> s.isActive() && s.getVehicleId().equals(vehicleId))
                .findFirst();
    }

    @Override
    public ParkingSession save(ParkingSession session) {
        if (session.getId() == null) {
            session.setId(idSequence.getAndIncrement());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, session.getId() + 1));
        }
        store.put(session.getId(), session);
        return session;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return store.containsKey(id);
    }
}
