package com.gymtrack.api.controller;

import com.gymtrack.api.dto.performedset.PerformedSetCreateRequest;
import com.gymtrack.api.dto.performedset.PerformedSetResponse;
import com.gymtrack.api.dto.performedset.PerformedSetUpdateRequest;
import com.gymtrack.api.service.PerformedSetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/performed-sets")
@Tag(name = "Performed Sets", description = "CRUD operations for sets performed in a workout session")
public class PerformedSetController {

    private final PerformedSetService performedSetService;

    public PerformedSetController(PerformedSetService performedSetService) {
        this.performedSetService = performedSetService;
    }

    @GetMapping("/session/{sessionId}")
    @Operation(summary = "Get all sets for a workout session")
    public List<PerformedSetResponse> findBySessionId(@PathVariable UUID sessionId) {
        return performedSetService.findBySessionId(sessionId);
    }

    @GetMapping("/session/{sessionId}/exercise/{exerciseId}")
    @Operation(summary = "Get all sets for a specific exercise inside a workout session")
    public List<PerformedSetResponse> findBySessionAndExercise(
            @PathVariable UUID sessionId,
            @PathVariable UUID exerciseId) {
        return performedSetService.findBySessionAndExercise(sessionId, exerciseId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a performed set by ID")
    public PerformedSetResponse findById(@PathVariable UUID id) {
        return performedSetService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new performed set")
    public PerformedSetResponse create(@Valid @RequestBody PerformedSetCreateRequest request) {
        return performedSetService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a performed set")
    public PerformedSetResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody PerformedSetUpdateRequest request) {
        return performedSetService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a performed set")
    public void delete(@PathVariable UUID id) {
        performedSetService.delete(id);
    }
}