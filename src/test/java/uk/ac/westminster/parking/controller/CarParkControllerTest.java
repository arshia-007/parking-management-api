package uk.ac.westminster.parking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.westminster.parking.dto.CarParkAvailabilityResponse;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.CarPark;
import uk.ac.westminster.parking.model.StandardSpace;
import uk.ac.westminster.parking.service.CarParkService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarParkController.class)
class CarParkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarParkService carParkService;

    @Test
    void listCarParksReturnsOk() throws Exception {
        when(carParkService.findAll()).thenReturn(List.of(
                new CarPark(1L, "Marylebone Central", "35 Marylebone Road, NW1", 120)
        ));

        mockMvc.perform(get("/car-parks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Marylebone Central"));
    }

    @Test
    void findSpacesByCarParkReturnsSpaces() throws Exception {
        when(carParkService.findSpacesByCarParkId(1L)).thenReturn(List.of(
                new StandardSpace(1L, 1L, "M-A01", 5.0, true, true)
        ));

        mockMvc.perform(get("/car-parks/1/spaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].spaceNumber").value("M-A01"))
                .andExpect(jsonPath("$[0].type").value("STANDARD"));
    }

    @Test
    void getAvailabilityReturnsCounts() throws Exception {
        when(carParkService.getAvailability(1L)).thenReturn(
                new CarParkAvailabilityResponse(1L, 2, 1, 1)
        );

        mockMvc.perform(get("/car-parks/1/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpaces").value(2))
                .andExpect(jsonPath("$.occupiedSpaces").value(1))
                .andExpect(jsonPath("$.availableSpaces").value(1));
    }

    @Test
    void missingCarParkReturns404() throws Exception {
        when(carParkService.findById(77L)).thenThrow(new NotFoundException("CarPark 77 not found"));

        mockMvc.perform(get("/car-parks/77"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}