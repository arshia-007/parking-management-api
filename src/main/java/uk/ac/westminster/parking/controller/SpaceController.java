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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.westminster.parking.model.Space;
import uk.ac.westminster.parking.service.SpaceService;

import java.util.List;

@Tag(name = "Spaces", description = "Manage standard, accessible, and EV charging parking spaces")
@RestController
@RequestMapping("/spaces")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @Operation(summary = "List or filter parking spaces by type and availability")
    @GetMapping
    public List<Space> findAll(
            @Parameter(description = "Optional filter: STANDARD, ACCESSIBLE, or EV_CHARGING")
            @RequestParam(required = false) String type,
            @Parameter(description = "Optional availability filter (true = unoccupied)")
            @RequestParam(required = false) Boolean available) {
        return spaceService.findAll(type, available);
    }

    @Operation(summary = "Get a parking space by ID")
    @GetMapping("/{id}")
    public Space findById(@PathVariable Long id) {
        return spaceService.findById(id);
    }

    @Operation(summary = "Create a new parking space (specify type: STANDARD, ACCESSIBLE, or EV_CHARGING)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Space create(@RequestBody Space space) {
        return spaceService.create(space);
    }

    @Operation(summary = "Update an existing parking space")
    @PutMapping("/{id}")
    public Space update(@PathVariable Long id, @RequestBody Space space) {
        return spaceService.update(id, space);
    }

    @Operation(summary = "Delete a parking space by ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        spaceService.deleteById(id);
    }
}
