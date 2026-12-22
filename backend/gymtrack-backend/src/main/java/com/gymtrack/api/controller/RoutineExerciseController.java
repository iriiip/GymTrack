package com.gymtrack.api.controller;

import com.gymtrack.api.dto.routineexercise.RoutineExerciseCreateRequest;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseResponse;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseUpdateRequest;
import com.gymtrack.api.service.RoutineExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routine-exercises")
@Tag(name = "Routine Exercises", description = "CRUD operations for exercises inside routines")
public class RoutineExerciseController {

    private final RoutineExerciseService routineExerciseService;

    public RoutineExerciseController(RoutineExerciseService routineExerciseService) {
        this.routineExerciseService = routineExerciseService;
    }

    @GetMapping
    @Operation(summary = "Get all routine-exercise relations")
    public List<RoutineExerciseResponse> findAll() {
        return routineExerciseService.findAll();
    }

    @GetMapping("/routine/{routineId}")
    @Operation(summary = "Get all exercises for a routine ordered by orderIndex")
    public List<RoutineExerciseResponse> findByRoutineId(@PathVariable UUID routineId) {
        return routineExerciseService.findByRoutineId(routineId);
    }

    @GetMapping("/routine/{routineId}/exercise/{exerciseId}")
    @Operation(summary = "Get a specific routine-exercise relation")
    public RoutineExerciseResponse findById(@PathVariable UUID routineId, @PathVariable UUID exerciseId) {
        return routineExerciseService.findById(routineId, exerciseId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an exercise to a routine")
    public RoutineExerciseResponse create(@Valid @RequestBody RoutineExerciseCreateRequest request) {
        return routineExerciseService.create(request);
    }

    @PutMapping("/routine/{routineId}/exercise/{exerciseId}")
    @Operation(summary = "Update the orderIndex of an exercise inside a routine")
    public RoutineExerciseResponse update(
            @PathVariable UUID routineId,
            @PathVariable UUID exerciseId,
            @Valid @RequestBody RoutineExerciseUpdateRequest request) {
        return routineExerciseService.update(routineId, exerciseId, request);
    }

    @DeleteMapping("/routine/{routineId}/exercise/{exerciseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove an exercise from a routine")
    public void delete(@PathVariable UUID routineId, @PathVariable UUID exerciseId) {
        routineExerciseService.delete(routineId, exerciseId);
    }
}