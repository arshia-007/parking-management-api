package uk.ac.westminster.parking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.StandardSpace;
import uk.ac.westminster.parking.repository.CarParkRepository;
import uk.ac.westminster.parking.repository.SpaceRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarParkServiceTest {

    @Mock
    private CarParkRepository carParkRepository;
    @Mock
    private SpaceRepository spaceRepository;

    private CarParkService service;

    @BeforeEach
    void setUp() {
        service = new CarParkService(carParkRepository, spaceRepository);
    }

    @Test
    void deleteByIdThrowsConflictWhenSpaceIsOccupied() {
        when(carParkRepository.existsById(1L)).thenReturn(true);
        when(spaceRepository.findByCarParkId(1L)).thenReturn(List.of(
                new StandardSpace(1L, 1L, "M-A01", 5.00, true, true)
        ));

        assertThrows(ConflictException.class, () -> service.deleteById(1L));
        verify(carParkRepository, never()).deleteById(1L);
    }

    @Test
    void deleteByIdDeletesWhenAllSpacesAreFree() {
        when(carParkRepository.existsById(2L)).thenReturn(true);
        when(spaceRepository.findByCarParkId(2L)).thenReturn(List.of(
                new StandardSpace(2L, 2L, "C-A01", 5.00, false, false)
        ));

        service.deleteById(2L);
        verify(carParkRepository).deleteById(2L);
    }

    @Test
    void deleteByIdThrowsNotFoundWhenCarParkMissing() {
        when(carParkRepository.existsById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.deleteById(99L));
        verify(carParkRepository, never()).deleteById(99L);
    }
}
