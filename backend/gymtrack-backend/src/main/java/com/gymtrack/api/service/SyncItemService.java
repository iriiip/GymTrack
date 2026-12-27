package com.gymtrack.api.service;

import com.gymtrack.api.dto.exercise.ExerciseCreateRequest;
import com.gymtrack.api.dto.exercise.ExerciseUpdateRequest;
import com.gymtrack.api.dto.performedset.PerformedSetUpdateRequest;
import com.gymtrack.api.dto.routine.RoutineCreateRequest;
import com.gymtrack.api.dto.routine.RoutineUpdateRequest;
import com.gymtrack.api.dto.sync.*;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionCreateRequest;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionUpdateRequest;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.PerformedSet;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.PerformedSetRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.repository.WorkoutSessionRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

// Guarda UN cambio de la app. Cada método es una transacción propia: si un cambio falla, los demás se guardan.
// Las reglas de negocio no se repiten aquí: se usan los servicios que ya existen.
@Service
public class SyncItemService {
    private final ExerciseService exerciseService;
    private final RoutineService routineService;
    private final WorkoutSessionService sessionService;
    private final PerformedSetService performedSetService;
    private final ExerciseRepository exerciseRepository;
    private final RoutineRepository routineRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final PerformedSetRepository performedSetRepository;
    private final UserRepository userRepository;

    public SyncItemService(ExerciseService exerciseService, RoutineService routineService,
                           WorkoutSessionService sessionService, PerformedSetService performedSetService,
                           ExerciseRepository exerciseRepository, RoutineRepository routineRepository,
                           WorkoutSessionRepository sessionRepository,
                           PerformedSetRepository performedSetRepository, UserRepository userRepository) {
        this.exerciseService = exerciseService;
        this.routineService = routineService;
        this.sessionService = sessionService;
        this.performedSetService = performedSetService;
        this.exerciseRepository = exerciseRepository;
        this.routineRepository = routineRepository;
        this.sessionRepository = sessionRepository;
        this.performedSetRepository = performedSetRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SyncItemResult saveExercise(SyncExercise item) {
        lockCurrentUser();
        Exercise current = exerciseRepository.findByIdForUpdate(item.id()).orElse(null);
        Instant updatedAt;
        if (current == null) {
            updatedAt = exerciseService.createExercise(new ExerciseCreateRequest(
                    item.id(), SecurityUtils.currentUserId(), item.name(), item.muscleGroup(),
                    item.description(), item.mediaKey())).updatedAt();
        } else {
            SecurityUtils.requireOwner(current.getUserId());
            if (hasChanged(item.baseUpdatedAt(), current.getUpdatedAt(), current.getDeletedAt())) {
                return SyncItemResult.conflict(SyncEntity.EXERCISE, item.id());
            }
            updatedAt = exerciseService.updateExercise(item.id(), new ExerciseUpdateRequest(
                    item.name(), item.muscleGroup(), item.description(), item.mediaKey())).updatedAt();
        }
        return SyncItemResult.applied(SyncEntity.EXERCISE, item.id(), updatedAt);
    }

    @Transactional
    public SyncItemResult saveRoutine(SyncRoutine item) {
        lockCurrentUser();
        Routine current = routineRepository.findByIdForUpdate(item.id()).orElse(null);
        Instant updatedAt;
        if (current == null) {
            updatedAt = routineService.createRoutine(new RoutineCreateRequest(
                    item.id(), SecurityUtils.currentUserId(), item.name(), item.description(),
                    item.exerciseIds())).updatedAt();
        } else {
            SecurityUtils.requireOwner(current.getUserId());
            if (hasChanged(item.baseUpdatedAt(), current.getUpdatedAt(), current.getDeletedAt())) {
                return SyncItemResult.conflict(SyncEntity.ROUTINE, item.id());
            }
            updatedAt = routineService.updateRoutine(item.id(), new RoutineUpdateRequest(
                    item.name(), item.description(), item.exerciseIds())).updatedAt();
        }
        return SyncItemResult.applied(SyncEntity.ROUTINE, item.id(), updatedAt);
    }

    @Transactional
    public SyncItemResult saveWorkoutSession(SyncWorkoutSession item) {
        lockCurrentUser();
        WorkoutSession current = sessionRepository.findByIdForUpdate(item.id()).orElse(null);
        Instant updatedAt;
        if (current == null) {
            updatedAt = sessionService.createSession(new WorkoutSessionCreateRequest(
                    item.id(), SecurityUtils.currentUserId(), activeRoutineOrNull(item.routineId()),
                    item.startedAt(), item.notes())).updatedAt();
            // createSession no admite fecha de fin: si el entrenamiento ya terminó, se guarda después
            if (item.finishedAt() != null) {
                updatedAt = updateSession(item);
            }
        } else {
            SecurityUtils.requireOwner(current.getUserId());
            if (hasChanged(item.baseUpdatedAt(), current.getUpdatedAt(), current.getDeletedAt())) {
                return SyncItemResult.conflict(SyncEntity.WORKOUT_SESSION, item.id());
            }
            updatedAt = updateSession(item);
        }
        return SyncItemResult.applied(SyncEntity.WORKOUT_SESSION, item.id(), updatedAt);
    }

    @Transactional
    public SyncItemResult savePerformedSet(SyncPerformedSet item) {
        lockCurrentUser();
        PerformedSet current = performedSetRepository.findByIdForUpdate(item.id()).orElse(null);
        Instant updatedAt;
        if (current == null) {
            updatedAt = createPerformedSet(item).getUpdatedAt();
        } else {
            requireSetOwner(current);
            if (hasChanged(item.baseUpdatedAt(), current.getUpdatedAt(), current.getDeletedAt())) {
                return SyncItemResult.conflict(SyncEntity.PERFORMED_SET, item.id());
            }
            updatedAt = performedSetService.update(item.id(), new PerformedSetUpdateRequest(
                    item.setNumber(), item.weightKg(), item.reps(), item.isCompleted())).updatedAt();
        }
        return SyncItemResult.applied(SyncEntity.PERFORMED_SET, item.id(), updatedAt);
    }

    @Transactional
    public SyncItemResult delete(SyncDeletion item) {
        lockCurrentUser();
        UUID id = item.id();
        Instant updatedAt;
        Instant deletedAt;
        switch (item.type()) {
            case EXERCISE -> {
                Exercise current = exerciseRepository.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
                SecurityUtils.requireOwner(current.getUserId());
                updatedAt = current.getUpdatedAt();
                deletedAt = current.getDeletedAt();
            }
            case ROUTINE -> {
                Routine current = routineRepository.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
                SecurityUtils.requireOwner(current.getUserId());
                updatedAt = current.getUpdatedAt();
                deletedAt = current.getDeletedAt();
            }
            case WORKOUT_SESSION -> {
                WorkoutSession current = sessionRepository.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
                SecurityUtils.requireOwner(current.getUserId());
                updatedAt = current.getUpdatedAt();
                deletedAt = current.getDeletedAt();
            }
            case PERFORMED_SET -> {
                PerformedSet current = performedSetRepository.findByIdForUpdate(id).orElseThrow(() -> notFound(id));
                requireSetOwner(current);
                updatedAt = current.getUpdatedAt();
                deletedAt = current.getDeletedAt();
            }
            default -> throw new IllegalStateException("Tipo no soportado: " + item.type());
        }

        // Ya estaba borrado (en otro móvil, o porque la app reintenta): el resultado es el que se quería
        if (deletedAt != null) {
            return SyncItemResult.applied(item.type(), id, updatedAt);
        }
        if (hasChanged(item.baseUpdatedAt(), updatedAt, null)) {
            return SyncItemResult.conflict(item.type(), id);
        }

        switch (item.type()) {
            case EXERCISE -> exerciseService.deleteExercise(id);
            case ROUTINE -> routineService.deleteRoutine(id);
            case WORKOUT_SESSION -> sessionService.deleteSession(id);
            case PERFORMED_SET -> performedSetService.delete(id);
        }
        return SyncItemResult.applied(item.type(), id, null);
    }

    // Los cambios de un mismo usuario se guardan de uno en uno. Así, si la app reintenta un envío
    // que todavía se estaba guardando, el segundo espera y ve lo que hizo el primero.
    private void lockCurrentUser() {
        UUID userId = SecurityUtils.currentUserId();
        userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + userId));
    }

    // ¿Alguien ha cambiado o borrado el dato desde que la app lo recibió?
    private boolean hasChanged(Instant baseUpdatedAt, Instant currentUpdatedAt, Instant deletedAt) {
        return deletedAt != null
                || baseUpdatedAt == null
                || !baseUpdatedAt.truncatedTo(ChronoUnit.MICROS).equals(currentUpdatedAt);
    }

    private Instant updateSession(SyncWorkoutSession item) {
        return sessionService.updateSession(item.id(), new WorkoutSessionUpdateRequest(
                item.startedAt(), item.finishedAt(), item.notes())).updatedAt();
    }

    // Si la rutina se borró en otro móvil, el entrenamiento se guarda igual, pero sin rutina
    private UUID activeRoutineOrNull(UUID routineId) {
        if (routineId == null) return null;
        return routineRepository.findByIdAndDeletedAtIsNull(routineId).map(Routine::getId).orElse(null);
    }

    // No usa PerformedSetService.create porque rechaza ejercicios borrados, y aquí el entrenamiento ya se hizo:
    // si el ejercicio se borró después en otro móvil, la serie no se puede perder.
    private PerformedSet createPerformedSet(SyncPerformedSet item) {
        WorkoutSession session = sessionRepository.findByIdAndDeletedAtIsNull(item.sessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Sesión no encontrada con id: " + item.sessionId()));
        SecurityUtils.requireOwner(session.getUserId());

        Exercise exercise = exerciseRepository.findById(item.exerciseId())
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + item.exerciseId()));
        if (exercise.getUserId() != null) {
            SecurityUtils.requireOwner(exercise.getUserId());
        }

        return performedSetRepository.save(new PerformedSet(item.id(), item.sessionId(), item.exerciseId(),
                item.setNumber(), item.weightKg(), item.reps(), item.isCompleted()));
    }

    // La serie no guarda el usuario: el dueño es el de su sesión
    private void requireSetOwner(PerformedSet set) {
        WorkoutSession session = sessionRepository.findById(set.getSessionId())
                .orElseThrow(() -> notFound(set.getSessionId()));
        SecurityUtils.requireOwner(session.getUserId());
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Dato no encontrado con id: " + id);
    }
}
