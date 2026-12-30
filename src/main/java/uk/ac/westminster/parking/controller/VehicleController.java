package uk.ac.westminster.parking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.westminster.parking.model.ParkingSession;
import uk.ac.westminster.parking.model.Vehicle;
import uk.ac.westminster.parking.service.VehicleService;

import java.util.List;

@Tag(name = "Vehicles", description = "Manage registered vehicles and view their parking sessions")
@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @Operation(summary = "List all vehicles, optionally filtered by electric status")
    @GetMapping
    public List<Vehicle> findAll(
            @Parameter(description = "Optional filter: true for electric vehicles, false for non-electric")
            @RequestParam(required = false) Boolean electric) {
        return vehicleService.findAll(electric);
    }

    @Operation(summary = "Get a vehicle by ID")
    @GetMapping("/{id}")
    public Vehicle findById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    @Operation(summary = "Register a new vehicle")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle create(@RequestBody Vehicle vehicle) {
        return vehicleService.create(vehicle);
    }

    @Operation(summary = "Update an existing vehicle")
    @PutMapping("/{id}")
    public Vehicle update(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        return vehicleService.update(id, vehicle);
    }

    @Operation(summary = "Delete a vehicle by ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehicleService.deleteById(id);
    }

    @Operation(summary = "List all parking sessions for a vehicle (one-to-many)")
    @GetMapping("/{id}/sessions")
    public List<ParkingSession> findSessionsByVehicle(@PathVariable Long id) {
        return vehicleService.findSessionsByVehicleId(id);
    }
}
