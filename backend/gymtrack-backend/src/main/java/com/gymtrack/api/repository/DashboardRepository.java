package com.gymtrack.api.repository;

import com.gymtrack.api.model.WorkoutSession;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

// Consultas de solo lectura del dashboard. Suma la base de datos, y no Java, para no traer todo el historial.
// Solo cuentan los entrenamientos terminados y no borrados.
public interface DashboardRepository extends Repository<WorkoutSession, UUID> {

    // SQL nativo: restar dos fechas y sumar los segundos se hace con funciones de PostgreSQL
    @Query(nativeQuery = true, value = """
            select count(*) as workouts,
                   coalesce(sum(extract(epoch from finished_at - started_at)), 0) as seconds
            from workout_sessions
            where user_id = :userId
              and deleted_at is null
              and finished_at is not null
              and started_at >= :from
            """)
    SessionTotals sumSessions(UUID userId, Instant from);

    @Query("""
            select coalesce(sum(p.weightKg * p.reps), 0)
            from PerformedSet p join WorkoutSession s on s.id = p.sessionId
            where s.userId = :userId
              and s.deletedAt is null
              and s.finishedAt is not null
              and s.startedAt >= :from
              and p.deletedAt is null
              and p.isCompleted = true
            """)
    BigDecimal sumVolume(UUID userId, Instant from);

    @Query("""
            select coalesce(sum(p.weightKg * p.reps), 0)
            from PerformedSet p
            where p.sessionId = :sessionId and p.deletedAt is null and p.isCompleted = true
            """)
    BigDecimal sumSessionVolume(UUID sessionId);

    Optional<WorkoutSession> findFirstByUserIdAndDeletedAtIsNullAndFinishedAtIsNotNullOrderByStartedAtDesc(UUID userId);

    // Spring rellena esta interfaz con las columnas de sumSessions
    interface SessionTotals {
        long getWorkouts();

        BigDecimal getSeconds();
    }
}
