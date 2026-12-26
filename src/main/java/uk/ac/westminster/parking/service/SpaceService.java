package uk.ac.westminster.parking.service;

import org.springframework.stereotype.Service;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.repository.CarParkRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;

import java.util.List;

@Service
public class SpaceService {

    private final SpaceRepository spaceRepository;
    private final CarParkRepository carParkRepository;

    public SpaceService(SpaceRepository spaceRepository, CarParkRepository carParkRepository) {
        this.spaceRepository = spaceRepository;
        this.carParkRepository = carParkRepository;
    }

    public List<Space> findAll(String type, Boolean available) {
        return spaceRepository.findAll().stream()
                .filter(space -> type == null || type.isBlank()
                        || space.getSpaceType().equalsIgnoreCase(type.trim()))
                .filter(space -> available == null || space.isOccupied() != available)
                .toList();
    }

    public Space findById(Long id) {
        return spaceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Space " + id + " not found"));
    }

    public Space create(Space space) {
        validate(space);
        space.setId(null);
        return spaceRepository.save(space);
    }

    public Space update(Long id, Space updated) {
        findById(id);
        validate(updated);
        updated.setId(id);
        return spaceRepository.save(updated);
    }

    public void deleteById(Long id) {
        if (!spaceRepository.existsById(id)) {
            throw new NotFoundException("Space " + id + " not found");
        }
        spaceRepository.deleteById(id);
    }

    private void validate(Space space) {
        if (space == null) {
            throw new BadRequestException("Space body is required");
        }
        if (space.getCarParkId() == null || !carParkRepository.existsById(space.getCarParkId())) {
            throw new NotFoundException("CarPark " + space.getCarParkId() + " not found");
        }
        if (space.getSpaceNumber() == null || space.getSpaceNumber().isBlank()) {
            throw new BadRequestException("Space number cannot be empty");
        }
        if (space.getHourlyRate() <= 0) {
            throw new BadRequestException("Hourly rate must be greater than zero");
        }
    }
}
