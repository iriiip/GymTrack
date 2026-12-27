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

@RestController
@RequestMapping("/api/sync")
@Tag(name = "Sync", description = "Sincronización offline-first: primero push y después pull")
public class SyncController {
    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/push")
    @Operation(summary = "Enviar los cambios hechos sin conexión (devuelve el resultado de cada uno)")
    public ResponseEntity<SyncPushResponse> push(@Valid @RequestBody SyncPushRequest request) {
        return ResponseEntity.ok(syncService.push(request));
    }

    @GetMapping("/pull")
    @Operation(summary = "Recibir lo que ha cambiado desde la última sincronización (sin 'since', todo)")
    public ResponseEntity<SyncPullResponse> pull(@RequestParam(required = false) Instant since) {
        return ResponseEntity.ok(syncService.pull(since));
    }
}
