package com.gymtrack.api.service;

import com.gymtrack.api.dto.performedset.PerformedSetCreateRequest;
import com.gymtrack.api.dto.performedset.PerformedSetResponse;
import com.gymtrack.api.dto.performedset.PerformedSetUpdateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.PerformedSet;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.PerformedSetRepository;
import com.gymtrack.api.repository.WorkoutSessionRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PerformedSetService {

    private final PerformedSetRepository performedSetRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final ExerciseRepository exerciseRepository;

    public PerformedSetService(PerformedSetRepository performedSetRepository,
                               WorkoutSessionRepository workoutSessionRepository,
                               ExerciseRepository exerciseRepository) {
        this.performedSetRepository = performedSetRepository;
        this.workoutSessionRepository = workoutSessionRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional(readOnly = true)
    public List<PerformedSetResponse> findBySessionId(UUID sessionId) {
        checkSessionOwner(sessionId);
        return performedSetRepository.findAllBySessionIdAndDeletedAtIsNullOrderByExerciseIdAscSetNumberAsc(sessionId)
                .stream()
                .map(PerformedSetResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PerformedSetResponse> findBySessionAndExercise(UUID sessionId, UUID exerciseId) {
        checkSessionOwner(sessionId);
        checkExerciseAccessible(exerciseId);
        return performedSetRepository.findAllBySessionIdAndExerciseIdAndDeletedAtIsNullOrderBySetNumberAsc(sessionId, exerciseId)
                .stream()
                .map(PerformedSetResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PerformedSetResponse findById(UUID id) {
        PerformedSet entity = performedSetRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serie no encontrada con id: " + id));
        checkSessionOwner(entity.getSessionId());
        return PerformedSetResponse.fromEntity(entity);
    }

    @Transactional
    public PerformedSetResponse create(PerformedSetCreateRequest request) {
        checkSessionOwner(request.sessionId());
        checkExerciseAccessible(request.exerciseId());

        if (performedSetRepository.existsById(request.id())) {
            throw new ConflictException("Ya existe una serie con el id: " + request.id());
        }

        PerformedSet entity = new PerformedSet(
                request.id(),
                request.sessionId(),
                request.exerciseId(),
                request.setNumber(),
                request.weightKg(),
                request.reps(),
                request.isCompleted()
        );
        return PerformedSetResponse.fromEntity(performedSetRepository.save(entity));
    }

    @Transactional
    public PerformedSetResponse update(UUID id, PerformedSetUpdateRequest request) {
        PerformedSet entity = performedSetRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serie no encontrada con id: " + id));
        checkSessionOwner(entity.getSessionId());

        entity.setSetNumber(request.setNumber());
        entity.setWeightKg(request.weightKg());
        entity.setReps(request.reps());
        entity.setIsCompleted(request.isCompleted());

        return PerformedSetResponse.fromEntity(performedSetRepository.saveAndFlush(entity));
    }

    // Borrado lógico: se rellena deleted_at para que los demás dispositivos se enteren
    @Transactional
    public void delete(UUID id) {
        PerformedSet entity = performedSetRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serie no encontrada con id: " + id));
        checkSessionOwner(entity.getSessionId());
        entity.setDeletedAt(Instant.now());
        performedSetRepository.save(entity);
    }

    private void checkSessionOwner(UUID sessionId) {
        WorkoutSession session = workoutSessionRepository.findByIdAndDeletedAtIsNull(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Sesión no encontrada con id: " + sessionId));
        SecurityUtils.requireOwner(session.getUserId());
    }

    private void checkExerciseAccessible(UUID exerciseId) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + exerciseId));
        if (exercise.getUserId() != null) {
            SecurityUtils.requireOwner(exercise.getUserId());
        }
    }
}