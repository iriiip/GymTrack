package com.gymtrack.api.service;

import com.gymtrack.api.dto.dashboard.DashboardResponse;
import com.gymtrack.api.dto.dashboard.LastWorkout;
import com.gymtrack.api.dto.dashboard.WorkoutStats;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.DashboardRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

@Service
public class DashboardService {
    private final DashboardRepository dashboardRepository;
    private final RoutineRepository routineRepository;

    public DashboardService(DashboardRepository dashboardRepository, RoutineRepository routineRepository) {
        this.dashboardRepository = dashboardRepository;
        this.routineRepository = routineRepository;
    }

    // El usuario sale del token, no de la petición: nadie puede pedir el dashboard de otro
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(ZoneId zone) {
        UUID userId = SecurityUtils.currentUserId();
        return new DashboardResponse(
                stats(userId, startOfWeek(zone)),
                stats(userId, Instant.EPOCH),
                lastWorkout(userId)
        );
    }

    private WorkoutStats stats(UUID userId, Instant from) {
        DashboardRepository.SessionTotals totals = dashboardRepository.sumSessions(userId, from);
        return new WorkoutStats(
                totals.getWorkouts(),
                totals.getSeconds().longValue() / 60,
                dashboardRepository.sumVolume(userId, from)
        );
    }

    private LastWorkout lastWorkout(UUID userId) {
        return dashboardRepository.findFirstByUserIdAndDeletedAtIsNullAndFinishedAtIsNotNullOrderByStartedAtDesc(userId)
                .map(this::toLastWorkout)
                .orElse(null);
    }

    private LastWorkout toLastWorkout(WorkoutSession session) {
        // Se busca aunque la rutina esté borrada: el entrenamiento se hizo con ella
        String routineName = session.getRoutineId() == null ? null
                : routineRepository.findById(session.getRoutineId()).map(Routine::getName).orElse(null);
        return new LastWorkout(
                session.getId(),
                routineName,
                session.getStartedAt(),
                session.getFinishedAt(),
                Duration.between(session.getStartedAt(), session.getFinishedAt()).toMinutes(),
                dashboardRepository.sumSessionVolume(session.getId())
        );
    }

    // La semana empieza el lunes a las 00:00 en la hora del usuario, no en la del servidor
    private Instant startOfWeek(ZoneId zone) {
        return LocalDate.now(zone)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(zone)
                .toInstant();
    }
}
