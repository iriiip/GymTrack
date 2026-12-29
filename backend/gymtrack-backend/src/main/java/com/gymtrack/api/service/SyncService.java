package com.gymtrack.api.service;

import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.performedSet.PerformedSetResponse;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.sync.*;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionResponse;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ForbiddenException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.PerformedSet;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.PerformedSetRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.repository.WorkoutSessionRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Sincroniza los datos de la app con los del servidor.
 *
 * <p>{@link #push} guarda lo que envía la app y {@link #pull} le devuelve lo que ha cambiado. La app
 * debe llamar primero a {@code push} y después a {@code pull}.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Service
public class SyncService {
    // Margen por si otra petición estaba guardando justo durante el pull.
    // Algún dato puede llegar dos veces, pero no importa: la app lo reemplaza por el mismo.
    private static final Duration SAFETY_MARGIN = Duration.ofSeconds(10);

    private final SyncItemService itemService;
    private final ExerciseRepository exerciseRepository;
    private final RoutineRepository routineRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final PerformedSetRepository performedSetRepository;

    public SyncService(SyncItemService itemService, ExerciseRepository exerciseRepository,
                       RoutineRepository routineRepository, WorkoutSessionRepository sessionRepository,
                       PerformedSetRepository performedSetRepository) {
        this.itemService = itemService;
        this.exerciseRepository = exerciseRepository;
        this.routineRepository = routineRepository;
        this.sessionRepository = sessionRepository;
        this.performedSetRepository = performedSetRepository;
    }

    /**
     * Guarda los cambios de la app y apunta qué ha pasado con cada uno.
     *
     * <p>No lleva {@code @Transactional} a propósito: cada cambio es una transacción propia, en
     * {@link SyncItemService}, y uno que falle no deshace los demás.
     *
     * @param request cambios y borrados hechos en la app
     * @return un resultado por cada cambio recibido
     */
    public SyncPushResponse push(SyncPushRequest request) {
        List<SyncItemResult> results = new ArrayList<>();

        // Primero lo que otros datos necesitan: ejercicios, rutinas, sesiones y series
        for (SyncExercise item : request.exercises()) {
            results.add(attempt(SyncEntity.EXERCISE, item.id(), () -> itemService.saveExercise(item)));
        }
        for (SyncRoutine item : request.routines()) {
            results.add(attempt(SyncEntity.ROUTINE, item.id(), () -> itemService.saveRoutine(item)));
        }
        for (SyncWorkoutSession item : request.workoutSessions()) {
            results.add(attempt(SyncEntity.WORKOUT_SESSION, item.id(), () -> itemService.saveWorkoutSession(item)));
        }
        for (SyncPerformedSet item : request.performedSets()) {
            results.add(attempt(SyncEntity.PERFORMED_SET, item.id(), () -> itemService.savePerformedSet(item)));
        }

        // Los borrados, al revés: las series antes que su sesión
        List<SyncDeletion> deletions = request.deletions().stream()
                .sorted(Comparator.comparing(SyncDeletion::type).reversed())
                .toList();
        for (SyncDeletion item : deletions) {
            results.add(attempt(item.type(), item.id(), () -> itemService.delete(item)));
        }
        return new SyncPushResponse(results);
    }

    /**
     * Devuelve lo que ha cambiado desde una fecha.
     *
     * <p>Usa {@code REPEATABLE_READ} para que las cuatro consultas vean la misma foto de la base de datos.
     *
     * @param since fecha de la última sincronización, o {@code null} la primera vez para recibir todo
     * @return datos nuevos o modificados, datos que hay que borrar y la fecha para el próximo pull
     */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public SyncPullResponse pull(Instant since) {
        UUID userId = SecurityUtils.currentUserId();
        Instant from = since == null ? Instant.EPOCH : since;
        Instant nextSince = Instant.now().minus(SAFETY_MARGIN).truncatedTo(ChronoUnit.MICROS);

        List<Exercise> exercises = exerciseRepository.findChangedSince(userId, from);
        List<Routine> routines = routineRepository.findByUserIdAndUpdatedAtGreaterThanEqual(userId, from);
        List<WorkoutSession> sessions = sessionRepository.findByUserIdAndUpdatedAtGreaterThanEqual(userId, from);
        List<PerformedSet> sets = performedSetRepository.findChangedSince(userId, from);

        // La primera vez la app está vacía: no hay nada que borrar
        List<SyncDeletedItem> deletions = new ArrayList<>();
        if (since != null) {
            exercises.stream().filter(e -> e.getDeletedAt() != null)
                    .forEach(e -> deletions.add(new SyncDeletedItem(SyncEntity.EXERCISE, e.getId(), e.getDeletedAt())));
            routines.stream().filter(r -> r.getDeletedAt() != null)
                    .forEach(r -> deletions.add(new SyncDeletedItem(SyncEntity.ROUTINE, r.getId(), r.getDeletedAt())));
            sessions.stream().filter(s -> s.getDeletedAt() != null)
                    .forEach(s -> deletions.add(new SyncDeletedItem(SyncEntity.WORKOUT_SESSION, s.getId(), s.getDeletedAt())));
            sets.stream().filter(p -> p.getDeletedAt() != null)
                    .forEach(p -> deletions.add(new SyncDeletedItem(SyncEntity.PERFORMED_SET, p.getId(), p.getDeletedAt())));
        }

        return new SyncPullResponse(
                nextSince,
                exercises.stream().filter(e -> e.getDeletedAt() == null).map(ExerciseResponse::fromEntity).toList(),
                routines.stream().filter(r -> r.getDeletedAt() == null).map(RoutineResponse::fromEntity).toList(),
                sessions.stream().filter(s -> s.getDeletedAt() == null).map(WorkoutSessionResponse::fromEntity).toList(),
                sets.stream().filter(p -> p.getDeletedAt() == null).map(PerformedSetResponse::fromEntity).toList(),
                deletions
        );
    }

    /**
     * Intenta guardar un cambio.
     *
     * <p>Si incumple una regla, se apunta como {@code REJECTED} y se sigue con el siguiente.
     */
    private SyncItemResult attempt(SyncEntity type, UUID id, Supplier<SyncItemResult> change) {
        try {
            return change.get();
        } catch (ResourceNotFoundException | ConflictException | ForbiddenException ex) {
            return SyncItemResult.rejected(type, id, ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            return SyncItemResult.rejected(type, id, "La base de datos no admite estos datos");
        }
    }
}
