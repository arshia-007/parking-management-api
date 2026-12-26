package uk.ac.westminster.parking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.westminster.parking.dto.ParkingSummaryResponse;
import uk.ac.westminster.parking.exception.BadRequestException;
import uk.ac.westminster.parking.exception.ConflictException;
import uk.ac.westminster.parking.exception.NotFoundException;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.service.ParkingSessionService;

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParkingSessionController.class)
class ParkingSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParkingSessionService sessionService;

    @Test
    void startSessionReturns201WhenValid() throws Exception {
        ParkingSession created = new ParkingSession(10L, 2L, 3L,
                LocalDateTime.of(2026, 12, 23, 12, 0), null, 0, 0, 0, true);
        when(sessionService.startSession(eq(2L), eq(3L), any(LocalDateTime.class))).thenReturn(created);

        String body = """
                {
                  "spaceId": 2,
                  "vehicleId": 3,
                  "startTime": "2026-12-23T12:00:00"
                }
                """;

        mockMvc.perform(post("/sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void startSessionReturns409OnConflict() throws Exception {
        when(sessionService.startSession(eq(1L), eq(3L), any(LocalDateTime.class)))
                .thenThrow(new ConflictException("Space 1 is currently occupied"));

        String body = """
                {
                  "spaceId": 1,
                  "vehicleId": 3,
                  "startTime": "2026-12-23T12:00:00"
                }
                """;

        mockMvc.perform(post("/sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Space 1 is currently occupied"));
    }

    @Test
    void getMissingSessionReturns404() throws Exception {
        when(sessionService.findById(999L)).thenThrow(new NotFoundException("ParkingSession 999 not found"));

        mockMvc.perform(get("/sessions/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("ParkingSession 999 not found"));
    }

    @Test
    void endSessionReturns400WhenEndTimeInvalid() throws Exception {
        when(sessionService.endSession(eq(4L), any(LocalDateTime.class)))
                .thenThrow(new BadRequestException("endTime must be after startTime"));

        String body = """
                {
                  "endTime": "2026-12-23T08:00:00"
                }
                """;

        mockMvc.perform(post("/sessions/4/end")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getSummaryReturnsAggregatedMetrics() throws Exception {
        ParkingSummaryResponse summary = new ParkingSummaryResponse(
                5, 2, 3, 64.40, 21.47, Map.of("STANDARD", 10.00, "ACCESSIBLE", 14.40, "EV_CHARGING", 40.00));
        when(sessionService.getSummary()).thenReturn(summary);

        mockMvc.perform(get("/sessions/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSessions").value(5))
                .andExpect(jsonPath("$.totalRevenue").value(64.4));
    }
}
