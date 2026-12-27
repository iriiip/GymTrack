package com.gymtrack.api.service;

import com.gymtrack.api.dto.routineexercise.RoutineExerciseCreateRequest;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseResponse;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseUpdateRequest;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.RoutineExercise;
import com.gymtrack.api.model.RoutineExerciseId;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.RoutineExerciseRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RoutineExerciseService {

    private final RoutineExerciseRepository routineExerciseRepository;
    private final RoutineRepository routineRepository;
    private final ExerciseRepository exerciseRepository;

    public RoutineExerciseService(RoutineExerciseRepository routineExerciseRepository,
                                  RoutineRepository routineRepository,
                                  ExerciseRepository exerciseRepository) {
        this.routineExerciseRepository = routineExerciseRepository;
        this.routineRepository = routineRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional(readOnly = true)
    public List<RoutineExerciseResponse> findByRoutineId(UUID routineId) {
        checkRoutineOwner(routineId);
        return routineExerciseRepository.findAllByRoutineIdOrderByOrderIndexAsc(routineId)
                .stream()
                .map(RoutineExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoutineExerciseResponse findById(UUID routineId, UUID exerciseId) {
        checkRoutineOwner(routineId);
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        RoutineExercise entity = routineExerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId));
        return RoutineExerciseResponse.fromEntity(entity);
    }

    @Transactional
    public RoutineExerciseResponse create(RoutineExerciseCreateRequest request) {
        touchRoutine(checkRoutineOwner(request.routineId()));
        checkExerciseAccessible(request.exerciseId());
        RoutineExerciseId id = new RoutineExerciseId(request.routineId(), request.exerciseId());
        if (routineExerciseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Exercise is already in this routine");
        }

        RoutineExercise entity = new RoutineExercise(
                request.routineId(),
                request.exerciseId(),
                request.orderIndex()
        );
        return RoutineExerciseResponse.fromEntity(routineExerciseRepository.save(entity));
    }

    @Transactional
    public RoutineExerciseResponse update(UUID routineId, UUID exerciseId, RoutineExerciseUpdateRequest request) {
        touchRoutine(checkRoutineOwner(routineId));
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        RoutineExercise entity = routineExerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId));

        entity.setOrderIndex(request.orderIndex());
        return RoutineExerciseResponse.fromEntity(routineExerciseRepository.save(entity));
    }

    @Transactional
    public void delete(UUID routineId, UUID exerciseId) {
        touchRoutine(checkRoutineOwner(routineId));
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        if (!routineExerciseRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId);
        }
        routineExerciseRepository.deleteById(id);
    }

    // La rutina debe existir y ser del usuario autenticado
    private Routine checkRoutineOwner(UUID routineId) {
        Routine routine = routineRepository.findByIdAndDeletedAtIsNull(routineId)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + routineId));
        SecurityUtils.requireOwner(routine.getUserId());
        return routine;
    }

    // Cambiar sus ejercicios también es cambiar la rutina: sin la fecha nueva no se sincronizaría
    private void touchRoutine(Routine routine) {
        routine.setUpdatedAt(Instant.now());
        routineRepository.save(routine);
    }

    // El ejercicio debe existir y ser del catálogo oficial o del usuario autenticado
    private void checkExerciseAccessible(UUID exerciseId) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + exerciseId));
        if (exercise.getUserId() != null) {
            SecurityUtils.requireOwner(exercise.getUserId());
        }
    }
}
