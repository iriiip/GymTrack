package com.gymtrack.api.controller;

import com.gymtrack.api.dto.workoutSession.WorkoutSessionCreateRequest;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionResponse;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionUpdateRequest;
import com.gymtrack.api.service.WorkoutSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints para las sesiones de entrenamiento, es decir, los entrenamientos hechos por el usuario.
 *
 * <p>Todos necesitan un token JWT, y cada usuario solo puede ver y cambiar sus propias sesiones.
 * Las reglas están en {@link WorkoutSessionService}.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/workout-sessions")
@Tag(name = "Workout sessions", description = "Sesiones de entrenamiento realizadas")
public class WorkoutSessionController {
    private final WorkoutSessionService sessionService;

    public WorkoutSessionController(WorkoutSessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**
     * Inicia una sesión, con rutina o sin ella.
     *
     * @param request datos de la sesión, con el id generado por la app
     * @return 201 con la sesión creada
     */
    @PostMapping
    @Operation(summary = "Iniciar/registrar una sesión de entrenamiento")
    public ResponseEntity<WorkoutSessionResponse> createSession(
            @Valid @RequestBody WorkoutSessionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createSession(request));
    }

    /**
     * Devuelve una sesión del usuario autenticado.
     *
     * @param id UUID de la sesión
     * @return 200 con la sesión, 404 si no existe o 403 si es de otro usuario
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener una sesión por su UUID")
    public ResponseEntity<WorkoutSessionResponse> getSessionById(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.getSessionById(id));
    }

    /**
     * Devuelve el historial de entrenamientos de un usuario.
     *
     * @param userId UUID del usuario; debe ser el mismo del token
     * @return 200 con las sesiones, de la más reciente a la más antigua
     */
    @GetMapping
    @Operation(summary = "Historial de sesiones de un usuario (más recientes primero)")
    public ResponseEntity<List<WorkoutSessionResponse>> getSessionsByUser(@RequestParam UUID userId) {
        return ResponseEntity.ok(sessionService.getSessionsByUser(userId));
    }

    /**
     * Cambia las fechas y las notas de una sesión.
     *
     * @param id      UUID de la sesión
     * @param request fechas y notas nuevas
     * @return 200 con la sesión actualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar fechas y notas de una sesión")
    public ResponseEntity<WorkoutSessionResponse> updateSession(
            @PathVariable UUID id,
            @Valid @RequestBody WorkoutSessionUpdateRequest request) {
        return ResponseEntity.ok(sessionService.updateSession(id, request));
    }

    /**
     * Termina la sesión en este momento (botón «Finalizar entrenamiento»).
     *
     * @param id UUID de la sesión
     * @return 200 con la sesión terminada, o 409 si ya lo estaba
     */
    @PatchMapping("/{id}/finish")
    @Operation(summary = "Finalizar una sesión (fija la fecha de fin a ahora)")
    public ResponseEntity<WorkoutSessionResponse> finishSession(@PathVariable UUID id) {
        return ResponseEntity.ok(sessionService.finishSession(id));
    }

    /**
     * Borra una sesión y sus series. Es un borrado lógico.
     *
     * @param id UUID de la sesión
     * @return 204 sin contenido
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una sesión")
    public ResponseEntity<Void> deleteSession(@PathVariable UUID id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
