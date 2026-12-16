package com.gymtrack.api.controller;

import com.gymtrack.api.dto.workout_session.WorkoutSessionCreateRequest;
import com.gymtrack.api.dto.workout_session.WorkoutSessionResponse;
import com.gymtrack.api.dto.workout_session.WorkoutSessionUpdateRequest;
import com.gymtrack.api.service.WorkoutSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workout-sessions")
@Tag(name = "Workout sessions", description = "Sesiones de entrenamiento realizadas")
public class WorkoutSessionController {
    private final WorkoutSessionService sessionService;

    public WorkoutSessionController(WorkoutSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    @Operation(summary = "Iniciar/registrar una sesión de entrenamiento")
    public ResponseEntity<WorkoutSessionResponse> createSession(
            @Valid @RequestBody WorkoutSessionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createSession(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una sesión por su UUID")
    public ResponseEntity<WorkoutSessionResponse> getSessionById(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    @GetMapping
    @Operation(summary = "Historial de sesiones de un usuario (más recientes primero)")
    public ResponseEntity<List<WorkoutSessionResponse>> getSessionsByUser(@RequestParam UUID userId) {
        return ResponseEntity.ok(sessionService.getSessionsByUser(userId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar fechas y notas de una sesión")
    public ResponseEntity<WorkoutSessionResponse> updateSession(
            @PathVariable UUID id,
            @Valid @RequestBody WorkoutSessionUpdateRequest request) {
        return ResponseEntity.ok(sessionService.updateSession(id, request));
    }

    @PatchMapping("/{id}/finish")
    @Operation(summary = "Finalizar una sesión (fija la fecha de fin a ahora)")
    public ResponseEntity<WorkoutSessionResponse> finishSession(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.finishSession(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una sesión")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
