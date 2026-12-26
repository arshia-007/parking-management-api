package uk.ac.westminster.parking.repository;

import org.junit.jupiter.api.Test;
import uk.ac.westminster.parking.model.CarPark;
import uk.ac.westminster.parking.model.Space;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRepositoryTest {

    @Test
    void seededRepositoriesContainAtLeastFiveRecordsEach() {
        assertTrue(new InMemoryCarParkRepository().findAll().size() >= 5);
        assertTrue(new InMemorySpaceRepository().findAll().size() >= 5);
        assertTrue(new InMemoryVehicleRepository().findAll().size() >= 5);
        assertTrue(new InMemoryParkingSessionRepository().findAll().size() >= 5);
        assertTrue(new InMemoryWaitlistRepository().findAll().size() >= 5);
    }

    @Test
    void carParkRepositorySupportsSaveFindAndDelete() {
        CarParkRepository repository = new InMemoryCarParkRepository();
        CarPark created = repository.save(new CarPark(null, "Regent Park West", "NW1", 40));

        assertTrue(repository.findById(created.getId()).isPresent());
        assertEquals("Regent Park West", repository.findById(created.getId()).get().getName());

        repository.deleteById(created.getId());
        assertFalse(repository.existsById(created.getId()));
    }

    @Test
    void spaceRepositoryFiltersByCarParkId() {
        SpaceRepository repository = new InMemorySpaceRepository();
        List<Space> maryleboneSpaces = repository.findByCarParkId(1L);

        assertEquals(2, maryleboneSpaces.size());
        assertTrue(maryleboneSpaces.stream().allMatch(s -> s.getCarParkId().equals(1L)));
    }
}
