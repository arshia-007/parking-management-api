package uk.ac.westminster.parking.repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.parking.model.WaitlistEntry;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryWaitlistRepository implements WaitlistRepository {

    private final Map<Long, WaitlistEntry> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public InMemoryWaitlistRepository() {
        save(new WaitlistEntry(null, 1L, 3L, "STANDARD", LocalDateTime.of(2026, 12, 23, 8, 45), false, null));
        save(new WaitlistEntry(null, 4L, 4L, "EV_CHARGING", LocalDateTime.of(2026, 12, 23, 9, 15), false, null));
        save(new WaitlistEntry(null, 2L, 5L, "ACCESSIBLE", LocalDateTime.of(2026, 12, 22, 16, 0), true, 3L));
        save(new WaitlistEntry(null, 3L, 1L, "ACCESSIBLE", LocalDateTime.of(2026, 12, 21, 12, 30), true, 4L));
        save(new WaitlistEntry(null, 5L, 2L, "EV_CHARGING", LocalDateTime.of(2026, 12, 23, 10, 0), false, null));
    }

    @Override
    public List<WaitlistEntry> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(WaitlistEntry::getId))
                .toList();
    }

    @Override
    public Optional<WaitlistEntry> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<WaitlistEntry> findByCarParkId(Long carParkId) {
        return store.values().stream()
                .filter(entry -> entry.getCarParkId().equals(carParkId))
                .sorted(Comparator.comparing(WaitlistEntry::getRequestedAt))
                .toList();
    }

    @Override
    public WaitlistEntry save(WaitlistEntry entry) {
        if (entry.getId() == null) {
            entry.setId(idSequence.getAndIncrement());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, entry.getId() + 1));
        }
        store.put(entry.getId(), entry);
        return entry;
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
