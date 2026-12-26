package uk.ac.westminster.parking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.westminster.parking.dto.EndSessionRequest;
import uk.ac.westminster.parking.dto.ParkingSummaryResponse;
import uk.ac.westminster.parking.dto.StartSessionRequest;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.service.ParkingSessionService;

import java.util.List;

@Tag(name = "Parking Sessions", description = "Start and end parking sessions with tiered hourly pricing")
@RestController
@RequestMapping("/sessions")
public class ParkingSessionController {

    private final ParkingSessionService sessionService;

    public ParkingSessionController(ParkingSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Operation(summary = "List parking sessions, optionally filtered by active status")
    @GetMapping
    public List<ParkingSession> findAll(
            @Parameter(description = "Optional filter: true for active sessions, false for completed")
            @RequestParam(required = false) Boolean active) {
        return sessionService.findAll(active);
    }

    @Operation(summary = "Get a parking session summary with revenue broken down by space type")
    @GetMapping("/summary")
    public ParkingSummaryResponse getSummary() {
        return sessionService.getSummary();
    }

    @Operation(summary = "Get a parking session by ID")
    @GetMapping("/{id}")
    public ParkingSession findById(@PathVariable Long id) {
        return sessionService.findById(id);
    }

    @Operation(summary = "Start a new parking session (enforces space availability and single active vehicle session)")
    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSession startSession(@RequestBody StartSessionRequest request) {
        if (request == null) {
            return sessionService.startSession(null, null, null);
        }
        return sessionService.startSession(request.spaceId(), request.vehicleId(), request.startTime());
    }

    @Operation(summary = "End an active parking session and calculate the tiered hourly charge")
    @PostMapping("/{id}/end")
    public ParkingSession endSession(@PathVariable Long id, @RequestBody EndSessionRequest request) {
        return sessionService.endSession(id, request == null ? null : request.endTime());
    }

    @Operation(summary = "Delete a parking session by ID (frees the space if active)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sessionService.deleteById(id);
    }
}
