package com.gymtrack.api.controller;

import com.gymtrack.api.dto.dashboard.DashboardResponse;
import com.gymtrack.api.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Resumen de los entrenamientos del usuario autenticado")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Resumen de esta semana, totales y último entrenamiento",
            description = "zone es la zona horaria del móvil (por ejemplo Europe/Madrid) y decide cuándo empieza la semana")
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestParam(defaultValue = "Europe/Madrid") ZoneId zone) {
        return ResponseEntity.ok(dashboardService.getDashboard(zone));
    }
}
