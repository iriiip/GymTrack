package com.gymtrack.api.controller;


import com.gymtrack.api.dto.exercise.ExerciseCreateRequest;
import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.exercise.ExerciseUpdateRequest;
import com.gymtrack.api.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gymtrack.api.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/exercises")
@Tag(name = "Exercises", description = "Gestión del catálogo oficial y ejercicios personalizados")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo ejercicio")
    public ResponseEntity<ExerciseResponse> createExercise(@Valid @RequestBody ExerciseCreateRequest request) {
        ExerciseResponse created = exerciseService.createExercise(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un ejercicio por su UUID")
    public ResponseEntity<ExerciseResponse> getExerciseById(@PathVariable UUID id) {
        return ResponseEntity.ok(exerciseService.getExerciseById(id));
    }

    @GetMapping
    @Operation(summary = "Listar ejercicios activos paginados")
    public ResponseEntity<PageResponse<ExerciseResponse>> getAllExercises(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(exerciseService.getAllExercises(pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar ejercicios disponibles para un usuario paginados (catálogo oficial + propios)")
    public ResponseEntity<PageResponse<ExerciseResponse>> getExercisesByUser(
            @PathVariable UUID userId,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(exerciseService.getExercisesByUser(userId, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un ejercicio personalizado")
    public ResponseEntity<ExerciseResponse> updateExercise(
            @PathVariable UUID id,
            @Valid @RequestBody ExerciseUpdateRequest request) {
        return ResponseEntity.ok(exerciseService.updateExercise(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un ejercicio personalizado")
    public ResponseEntity<Void> deleteExercise(@PathVariable UUID id) {
        exerciseService.deleteExercise(id);
        return ResponseEntity.noContent().build();
    }

}
