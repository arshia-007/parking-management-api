package uk.ac.westminster.parking.repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.parking.model.AccessibleSpace;
import uk.ac.westminster.parking.model.EvChargingSpace;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.model.StandardSpace;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemorySpaceRepository implements SpaceRepository {

    private final Map<Long, Space> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public InMemorySpaceRepository() {
        // Spaces 1 and 5 are occupied to match the 2 seeded active sessions
        save(new StandardSpace(null, 1L, "M-A01", 5.00, true, true));
        save(new StandardSpace(null, 1L, "M-A02", 5.00, false, false));
        save(new AccessibleSpace(null, 2L, "C-B01", 5.00, false, true, 0.80));
        save(new AccessibleSpace(null, 3L, "H-B01", 4.00, false, true, 0.80));
        save(new EvChargingSpace(null, 4L, "P-E01", 6.00, true, 22.0, 2.50));
        save(new EvChargingSpace(null, 5L, "B-E01", 6.50, false, 7.4, 1.50));
    }

    @Override
    public List<Space> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Space::getId))
                .toList();
    }

    @Override
    public Optional<Space> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Space> findByCarParkId(Long carParkId) {
        return store.values().stream()
                .filter(space -> space.getCarParkId().equals(carParkId))
                .sorted(Comparator.comparing(Space::getId))
                .toList();
    }

    @Override
    public Space save(Space space) {
        if (space.getId() == null) {
            space.setId(idSequence.getAndIncrement());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, space.getId() + 1));
        }
        store.put(space.getId(), space);
        return space;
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
