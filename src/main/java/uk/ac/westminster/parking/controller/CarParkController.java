package uk.ac.westminster.parking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import org.springframework.web.bind.annotation.RestController;
import uk.ac.westminster.parking.dto.CarParkAvailabilityResponse;
import uk.ac.westminster.parking.model.CarPark;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.service.CarParkService;

import java.util.List;

@Tag(name = "Car Parks", description = "Manage car parks and browse their spaces")
@RestController
@RequestMapping("/car-parks")
public class CarParkController {

    private final CarParkService carParkService;

    public CarParkController(CarParkService carParkService) {
        this.carParkService = carParkService;
    }

    @Operation(summary = "List all car parks")
    @ApiResponse(responseCode = "200", description = "Car parks returned")
    @GetMapping
    public List<CarPark> findAll() {
        return carParkService.findAll();
    }

    @Operation(summary = "Get a car park by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car park found"),
            @ApiResponse(responseCode = "404", description = "Car park not found")
    })
    @GetMapping("/{id}")
    public CarPark findById(@PathVariable Long id) {
        return carParkService.findById(id);
    }

    @Operation(summary = "Create a new car park")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Car park created"),
            @ApiResponse(responseCode = "400", description = "Invalid car park data")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarPark create(@RequestBody CarPark carPark) {
        return carParkService.create(carPark);
    }

    @Operation(summary = "Update an existing car park")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Car park updated"),
            @ApiResponse(responseCode = "400", description = "Invalid car park data"),
            @ApiResponse(responseCode = "404", description = "Car park not found")
    })
    @PutMapping("/{id}")
    public CarPark update(@PathVariable Long id, @RequestBody CarPark carPark) {
        return carParkService.update(id, carPark);
    }

    @Operation(summary = "Delete a car park by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Car park deleted"),
            @ApiResponse(responseCode = "404", description = "Car park not found"),
            @ApiResponse(responseCode = "409", description = "Car park has occupied spaces")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        carParkService.deleteById(id);
    }

    @Operation(summary = "List all spaces belonging to a car park (one-to-many)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Spaces returned"),
            @ApiResponse(responseCode = "404", description = "Car park not found")
    })
    @GetMapping("/{id}/spaces")
    public List<Space> findSpacesByCarPark(@PathVariable Long id) {
        return carParkService.findSpacesByCarParkId(id);
    }

    @Operation(summary = "Get space availability counts for a car park")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Availability counts returned"),
            @ApiResponse(responseCode = "404", description = "Car park not found")
    })
    @GetMapping("/{id}/availability")
    public CarParkAvailabilityResponse getAvailability(@PathVariable Long id) {
        return carParkService.getAvailability(id);
    }
}