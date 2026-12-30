package uk.ac.westminster.parking.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.model.Vehicle;
import uk.ac.westminster.parking.repository.ParkingSessionRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ParkingSessionRepository sessionRepository;

    public VehicleService(VehicleRepository vehicleRepository, ParkingSessionRepository sessionRepository) {
        this.vehicleRepository = vehicleRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<Vehicle> findAll(Boolean electric) {
        return vehicleRepository.findAll().stream()
                .filter(vehicle -> electric == null || vehicle.isElectric() == electric)
                .toList();
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vehicle " + id + " not found"));
    }

    public Vehicle create(Vehicle vehicle) {
        validate(vehicle);
        vehicleRepository.findByRegistrationPlate(vehicle.getRegistrationPlate()).ifPresent(existing -> {
            throw new ConflictException("Registration plate '" + vehicle.getRegistrationPlate() + "' already exists");
        });
        vehicle.setId(null);
        vehicle.setRegistrationPlate(vehicle.getRegistrationPlate().trim().toUpperCase());
        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(Long id, Vehicle updated) {
        Vehicle existing = findById(id);
        validate(updated);
        String plate = updated.getRegistrationPlate().trim().toUpperCase();
        vehicleRepository.findByRegistrationPlate(plate)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("Registration plate '" + plate + "' already exists");
                });
        existing.setRegistrationPlate(plate);
        existing.setOwnerName(updated.getOwnerName().trim());
        existing.setVehicleType(updated.getVehicleType().trim().toUpperCase());
        existing.setElectric(updated.isElectric());
        return vehicleRepository.save(existing);
    }

    public void deleteById(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new NotFoundException("Vehicle " + id + " not found");
        }
        vehicleRepository.deleteById(id);
    }

    public List<ParkingSession> findSessionsByVehicleId(Long vehicleId) {
        findById(vehicleId);
        return sessionRepository.findByVehicleId(vehicleId);
    }

    private void validate(Vehicle vehicle) {
        if (vehicle == null) {
            throw new BadRequestException("Vehicle body is required");
        }
        if (vehicle.getRegistrationPlate() == null || vehicle.getRegistrationPlate().isBlank()) {
            throw new BadRequestException("Registration plate cannot be empty");
        }
        if (vehicle.getOwnerName() == null || vehicle.getOwnerName().isBlank()) {
            throw new BadRequestException("Owner name cannot be empty");
        }
        if (vehicle.getVehicleType() == null || vehicle.getVehicleType().isBlank()) {
            throw new BadRequestException("Vehicle type cannot be empty");
        }
    }
}
