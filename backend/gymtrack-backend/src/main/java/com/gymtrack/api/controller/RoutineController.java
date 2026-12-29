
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

import java.util.List;
import java.util.UUID;

/**
 * Endpoints para gestionar las rutinas de entrenamiento.
 *
 * <p>Todos necesitan un token JWT, y cada usuario solo puede ver y cambiar sus propias rutinas.
 * El controlador recibe la petición y responde; las reglas están en {@link RoutineService}.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/routines")
@Tag(name = "Routines", description = "Gestión de rutinas de entrenamiento")
public class RoutineController {
    private final RoutineService routineService;

    public RoutineController(RoutineService routineService) {
        this.routineService = routineService;
    }

    /**
     * Crea una rutina. El id lo genera la app, para poder crearla también sin conexión.
     *
     * @param request datos de la rutina y sus ejercicios en orden
     * @return 201 con la rutina creada
     */
    @PostMapping
    @Operation(summary = "Crear una nueva rutina")
    public ResponseEntity<RoutineResponse> createRoutine(@Valid @RequestBody RoutineCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(request));
    }

    /**
     * Devuelve una rutina del usuario autenticado.
     *
     * @param id UUID de la rutina
     * @return 200 con la rutina, 404 si no existe o 403 si es de otro usuario
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener una rutina por su UUID")
    public ResponseEntity<RoutineResponse> getRoutineById(@PathVariable UUID id) {
        return ResponseEntity.ok(routineService.getRoutineById(id));
    }

    /**
     * Lista las rutinas de un usuario, sin incluir las borradas.
     *
     * @param userId UUID del usuario; debe ser el mismo del token
     * @return 200 con las rutinas, de la modificada más recientemente a la más antigua
     */
    @GetMapping
    @Operation(summary = "Listar las rutinas de un usuario")
    public ResponseEntity<List<RoutineResponse>> getRoutinesByUser(@RequestParam UUID userId) {
        return ResponseEntity.ok(routineService.getRoutinesByUser(userId));
    }

    /**
     * Cambia el nombre, la descripción y los ejercicios de una rutina.
     *
     * @param id      UUID de la rutina
     * @param request datos nuevos; la lista de ejercicios sustituye a la anterior
     * @return 200 con la rutina actualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar nombre, descripción y ejercicios de una rutina")
    public ResponseEntity<RoutineResponse> updateRoutine(
            @PathVariable UUID id,
            @Valid @RequestBody RoutineUpdateRequest request) {
        return ResponseEntity.ok(routineService.updateRoutine(id, request));
    }

    /**
     * Borra una rutina. Es un borrado lógico: la fila sigue en la tabla, marcada como borrada.
     *
     * @param id UUID de la rutina
     * @return 204 sin contenido
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una rutina (borrado lógico)")
    public ResponseEntity<Void> deleteRoutine(@PathVariable UUID id) {
        routineService.deleteRoutine(id);
        return ResponseEntity.noContent().build();
    }
}