package com.gymtrack.api.controller;

import com.gymtrack.api.dto.sync.SyncPullResponse;
import com.gymtrack.api.dto.sync.SyncPushRequest;
import com.gymtrack.api.dto.sync.SyncPushResponse;
import com.gymtrack.api.service.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

/**
 * Endpoints de sincronización entre la app y el servidor.
 *
 * <p>La app funciona sin conexión y guarda los cambios en el móvil. Cuando vuelve la conexión, primero
 * envía los suyos ({@code push}) y después recibe los del servidor ({@code pull}).
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/sync")
@Tag(name = "Sync", description = "Sincronización offline-first: primero push y después pull")
public class SyncController {
    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    /**
     * Recibe los cambios hechos en la app sin conexión.
     *
     * <p>Responde 200 aunque algún cambio no se haya podido guardar: hay que mirar el estado de cada uno.
     *
     * @param request cambios y borrados pendientes de enviar
     * @return 200 con el resultado de cada cambio
     */
    @PostMapping("/push")
    @Operation(summary = "Enviar los cambios hechos sin conexión (devuelve el resultado de cada uno)")
    public ResponseEntity<SyncPushResponse> push(@Valid @RequestBody SyncPushRequest request) {
        return ResponseEntity.ok(syncService.push(request));
    }

    /**
     * Devuelve lo que ha cambiado en el servidor desde la última sincronización.
     *
     * @param since fecha {@code nextSince} del pull anterior; sin ella se devuelve todo
     * @return 200 con los datos nuevos, los modificados y los que hay que borrar
     */
    @GetMapping("/pull")
    @Operation(summary = "Recibir lo que ha cambiado desde la última sincronización (sin 'since', todo)")
    public ResponseEntity<SyncPullResponse> pull(@RequestParam(required = false) Instant since) {
        return ResponseEntity.ok(syncService.pull(since));
    }
}
