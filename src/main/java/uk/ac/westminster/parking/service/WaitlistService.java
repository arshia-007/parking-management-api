package uk.ac.westminster.parking.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.parking.dto.WaitlistRequest;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.model.WaitlistEntry;
import uk.ac.westminster.parking.repository.CarParkRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;
import uk.ac.westminster.parking.repository.VehicleRepository;
import uk.ac.westminster.parking.repository.WaitlistRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Personal extension (F9): manages a waitlist queue for drivers waiting
 * for a preferred space type in a car park.
 */
@Service
public class WaitlistService {

    private static final Set<String> VALID_SPACE_TYPES = Set.of("STANDARD", "ACCESSIBLE", "EV_CHARGING");

    private final WaitlistRepository waitlistRepository;
    private final CarParkRepository carParkRepository;
    private final VehicleRepository vehicleRepository;
    private final SpaceRepository spaceRepository;

    public WaitlistService(WaitlistRepository waitlistRepository,
                           CarParkRepository carParkRepository,
                           VehicleRepository vehicleRepository,
                           SpaceRepository spaceRepository) {
        this.waitlistRepository = waitlistRepository;
        this.carParkRepository = carParkRepository;
        this.vehicleRepository = vehicleRepository;
        this.spaceRepository = spaceRepository;
    }

    public List<WaitlistEntry> findAll(Long carParkId) {
        if (carParkId != null) {
            if (!carParkRepository.existsById(carParkId)) {
                throw new NotFoundException("CarPark " + carParkId + " not found");
            }
            return waitlistRepository.findByCarParkId(carParkId);
        }
        return waitlistRepository.findAll();
    }

    public WaitlistEntry findById(Long id) {
        return waitlistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("WaitlistEntry " + id + " not found"));
    }

    public WaitlistEntry join(WaitlistRequest request) {
        if (request == null || request.carParkId() == null || request.vehicleId() == null) {
            throw new BadRequestException("carParkId and vehicleId are required");
        }
        if (request.preferredSpaceType() == null || request.preferredSpaceType().isBlank()) {
            throw new BadRequestException("preferredSpaceType is required");
        }
        String spaceType = request.preferredSpaceType().trim().toUpperCase();
        if (!VALID_SPACE_TYPES.contains(spaceType)) {
            throw new BadRequestException("preferredSpaceType must be STANDARD, ACCESSIBLE, or EV_CHARGING");
        }
        if (!carParkRepository.existsById(request.carParkId())) {
            throw new NotFoundException("CarPark " + request.carParkId() + " not found");
        }
        if (!vehicleRepository.existsById(request.vehicleId())) {
            throw new NotFoundException("Vehicle " + request.vehicleId() + " not found");
        }

        boolean alreadyWaiting = waitlistRepository.findByCarParkId(request.carParkId()).stream()
                .anyMatch(entry -> !entry.isFulfilled() && entry.getVehicleId().equals(request.vehicleId()));
        if (alreadyWaiting) {
            throw new ConflictException("Vehicle " + request.vehicleId()
                    + " is already on the waitlist for car park " + request.carParkId());
        }

        WaitlistEntry entry = new WaitlistEntry(
                null,
                request.carParkId(),
                request.vehicleId(),
                spaceType,
                LocalDateTime.now(),
                false,
                null
        );
        return waitlistRepository.save(entry);
    }

    /**
     * Checks if a matching unoccupied space exists in the car park and allocates it to this entry.
     */
    public WaitlistEntry fulfil(Long id) {
        WaitlistEntry entry = findById(id);
        if (entry.isFulfilled()) {
            throw new ConflictException("WaitlistEntry " + id + " is already fulfilled");
        }

        Space availableSpace = spaceRepository.findByCarParkId(entry.getCarParkId()).stream()
                .filter(space -> !space.isOccupied()
                        && space.getSpaceType().equalsIgnoreCase(entry.getPreferredSpaceType()))
                .findFirst()
                .orElseThrow(() -> new ConflictException(
                        "No available " + entry.getPreferredSpaceType()
                                + " space in car park " + entry.getCarParkId()));

        entry.setFulfilled(true);
        entry.setAllocatedSpaceId(availableSpace.getId());
        return waitlistRepository.save(entry);
    }

    public void deleteById(Long id) {
        if (!waitlistRepository.existsById(id)) {
            throw new NotFoundException("WaitlistEntry " + id + " not found");
        }
        waitlistRepository.deleteById(id);
    }
}
