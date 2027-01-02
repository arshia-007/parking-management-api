package uk.ac.westminster.parking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.EvChargingSpace;
import uk.ac.westminster.parking.service.SpaceService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SpaceController.class)
class SpaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpaceService spaceService;

    @Test
    void filterSpacesByTypeReturnsMatchingSpaces() throws Exception {
        when(spaceService.findAll("EV_CHARGING", null)).thenReturn(List.of(
                new EvChargingSpace(5L, 4L, "P-E01", 6.0, true, 22.0, 2.5)
        ));

        mockMvc.perform(get("/spaces").param("type", "EV_CHARGING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].spaceNumber").value("P-E01"))
                .andExpect(jsonPath("$[0].type").value("EV_CHARGING"));
    }

    @Test
    void missingSpaceReturns404() throws Exception {
        when(spaceService.findById(88L)).thenThrow(new NotFoundException("Space 88 not found"));

        mockMvc.perform(get("/spaces/88"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}