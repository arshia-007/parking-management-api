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
import uk.ac.westminster.parking.dto.WaitlistRequest;
import uk.ac.westminster.parking.model.WaitlistEntry;
import uk.ac.westminster.parking.service.WaitlistService;

import java.util.List;

@Tag(name = "Waitlist (Extension F9)", description = "Personal extension: manage vehicle waitlist entries for preferred space types")
@RestController
@RequestMapping("/waitlist")
public class WaitlistController {

    private final WaitlistService waitlistService;

    public WaitlistController(WaitlistService waitlistService) {
        this.waitlistService = waitlistService;
    }

    @Operation(summary = "List waitlist entries, optionally filtered by car park ID")
    @GetMapping
    public List<WaitlistEntry> findAll(
            @Parameter(description = "Optional car park ID filter")
            @RequestParam(required = false) Long carParkId) {
        return waitlistService.findAll(carParkId);
    }

    @Operation(summary = "Get a waitlist entry by ID")
    @GetMapping("/{id}")
    public WaitlistEntry findById(@PathVariable Long id) {
        return waitlistService.findById(id);
    }

    @Operation(summary = "Add a vehicle to a car park waitlist for a preferred space type")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaitlistEntry join(@RequestBody WaitlistRequest request) {
        return waitlistService.join(request);
    }

    @Operation(summary = "Fulfil a waitlist entry when a matching unoccupied space is available")
    @PostMapping("/{id}/fulfil")
    public WaitlistEntry fulfil(@PathVariable Long id) {
        return waitlistService.fulfil(id);
    }

    @Operation(summary = "Remove a waitlist entry by ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        waitlistService.deleteById(id);
    }
}
