package uk.ac.westminster.parking.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.parking.dto.CarParkAvailabilityResponse;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.CarPark;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.repository.CarParkRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;

import java.util.List;

@Service
public class CarParkService {

    private final CarParkRepository carParkRepository;
    private final SpaceRepository spaceRepository;

    public CarParkService(CarParkRepository carParkRepository, SpaceRepository spaceRepository) {
        this.carParkRepository = carParkRepository;
        this.spaceRepository = spaceRepository;
    }

    public List<CarPark> findAll() {
        return carParkRepository.findAll();
    }

    public CarPark findById(Long id) {
        return carParkRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("CarPark " + id + " not found"));
    }

    public CarPark create(CarPark carPark) {
        validate(carPark);
        carPark.setId(null);
        return carParkRepository.save(carPark);
    }

    public CarPark update(Long id, CarPark updated) {
        CarPark existing = findById(id);
        validate(updated);
        existing.setName(updated.getName().trim());
        existing.setLocation(updated.getLocation().trim());
        existing.setTotalCapacity(updated.getTotalCapacity());
        return carParkRepository.save(existing);
    }

    public void deleteById(Long id) {
        if (!carParkRepository.existsById(id)) {
            throw new NotFoundException("CarPark " + id + " not found");
        }
        boolean hasOccupiedSpace = spaceRepository.findByCarParkId(id).stream()
                .anyMatch(Space::isOccupied);
        if (hasOccupiedSpace) {
            throw new ConflictException("Cannot delete CarPark " + id + " while it has occupied spaces");
        }
        carParkRepository.deleteById(id);
    }

    public List<Space> findSpacesByCarParkId(Long carParkId) {
        findById(carParkId);
        return spaceRepository.findByCarParkId(carParkId);
    }

    public CarParkAvailabilityResponse getAvailability(Long carParkId) {
        findById(carParkId);
        List<Space> spaces = spaceRepository.findByCarParkId(carParkId);
        long occupied = spaces.stream().filter(Space::isOccupied).count();
        return new CarParkAvailabilityResponse(carParkId, spaces.size(), occupied, spaces.size() - occupied);
    }

    private void validate(CarPark carPark) {
        if (carPark == null) {
            throw new BadRequestException("CarPark body is required");
        }
        if (carPark.getName() == null || carPark.getName().isBlank()) {
            throw new BadRequestException("CarPark name cannot be empty");
        }
        if (carPark.getLocation() == null || carPark.getLocation().isBlank()) {
            throw new BadRequestException("CarPark location cannot be empty");
        }
        if (carPark.getTotalCapacity() <= 0) {
            throw new BadRequestException("Total capacity must be greater than zero");
        }
    }
}