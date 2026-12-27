
package com.gymtrack.api.controller;


import com.gymtrack.api.dto.routine.RoutineCreateRequest;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.routine.RoutineUpdateRequest;
import com.gymtrack.api.service.RoutineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gymtrack.api.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routines")
@Tag(name = "Routines", description = "Gestión de rutinas de entrenamiento")
public class RoutineController {
    private final RoutineService routineService;

    public RoutineController(RoutineService routineService) {
        this.routineService = routineService;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva rutina")
    public ResponseEntity<RoutineResponse> createRoutine(@Valid @RequestBody RoutineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una rutina por su UUID")
    public ResponseEntity<RoutineResponse> getRoutineById(@PathVariable UUID id) {
        return ResponseEntity.ok(routineService.getRoutineById(id));
    }

    @GetMapping
    @Operation(summary = "Listar las rutinas de un usuario paginadas")
    public ResponseEntity<PageResponse<RoutineResponse>> getRoutinesByUser(
            @RequestParam UUID userId,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(routineService.getRoutinesByUser(userId, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar nombre, descripción y ejercicios de una rutina")
    public ResponseEntity<RoutineResponse> updateRoutine(
            @PathVariable UUID id,
            @Valid @RequestBody RoutineUpdateRequest request) {
        return ResponseEntity.ok(routineService.updateRoutine(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una rutina (borrado lógico)")
    public ResponseEntity<Void> deleteRoutine(@PathVariable UUID id) {
        routineService.deleteRoutine(id);
        return ResponseEntity.noContent().build();
    }
}