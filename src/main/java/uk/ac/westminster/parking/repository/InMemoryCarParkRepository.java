package uk.ac.westminster.parking.repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.parking.model.CarPark;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryCarParkRepository implements CarParkRepository {

    private final Map<Long, CarPark> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public InMemoryCarParkRepository() {
        save(new CarPark(null, "Marylebone Central", "35 Marylebone Road, NW1", 120));
        save(new CarPark(null, "Cavendish Square", "115 New Cavendish Street, W1W", 85));
        save(new CarPark(null, "Harrow Campus", "Watford Road, HA1", 200));
        save(new CarPark(null, "Paddington Basin", "2 Sheldon Square, W2", 150));
        save(new CarPark(null, "Baker Street North", "48 Baker Street, W1U", 60));
    }

    @Override
    public List<CarPark> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(CarPark::getId))
                .toList();
    }

    @Override
    public Optional<CarPark> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public CarPark save(CarPark carPark) {
        if (carPark.getId() == null) {
            carPark.setId(idSequence.getAndIncrement());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, carPark.getId() + 1));
        }
        store.put(carPark.getId(), carPark);
        return carPark;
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
