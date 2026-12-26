package uk.ac.westminster.parking.repository;

import org.springframework.stereotype.Repository;
import uk.ac.westminster.parking.model.Vehicle;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryVehicleRepository implements VehicleRepository {

    private final Map<Long, Vehicle> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public InMemoryVehicleRepository() {
        save(new Vehicle(null, "LD24 ABC", "Maya Gurung", "HATCHBACK", false));
        save(new Vehicle(null, "EV73 XYZ", "Daniel Patel", "SUV", true));
        save(new Vehicle(null, "LN22 KLM", "Hannah Brooks", "SEDAN", false));
        save(new Vehicle(null, "OV71 QWE", "Omar Hassan", "COMPACT", true));
        save(new Vehicle(null, "BD25 RST", "Sofia Novak", "VAN", false));
    }

    @Override
    public List<Vehicle> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Vehicle::getId))
                .toList();
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Vehicle> findByRegistrationPlate(String registrationPlate) {
        if (registrationPlate == null) {
            return Optional.empty();
        }
        String normalised = registrationPlate.trim().toUpperCase();
        return store.values().stream()
                .filter(v -> v.getRegistrationPlate() != null
                        && v.getRegistrationPlate().trim().toUpperCase().equals(normalised))
                .findFirst();
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            vehicle.setId(idSequence.getAndIncrement());
        } else {
            idSequence.updateAndGet(current -> Math.max(current, vehicle.getId() + 1));
        }
        store.put(vehicle.getId(), vehicle);
        return vehicle;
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
