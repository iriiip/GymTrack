package com.gymtrack.api.service;


import com.gymtrack.api.dto.routine.RoutineCreateRequest;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.routine.RoutineUpdateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ForbiddenException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import com.gymtrack.api.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class RoutineService {
    private final RoutineRepository routineRepository;
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;

    public RoutineService(RoutineRepository routineRepository, UserRepository userRepository,
                          ExerciseRepository exerciseRepository) {
        this.routineRepository = routineRepository;
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional
    public RoutineResponse createRoutine(@Valid RoutineCreateRequest request) {
        SecurityUtils.requireOwner(request.userId());
        if (!userRepository.existsById(request.userId())) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + request.userId());
        }
        if (routineRepository.existsById(request.id())) {
            throw new ConflictException("Ya existe una rutina con el id: " + request.id());
        }
        checkNoDuplicates(request.exerciseIds());
        checkExercisesAccessible(request.exerciseIds(), request.userId());

        Routine routine = new Routine();
        routine.setId(request.id());
        routine.setUserId(request.userId());
        routine.setName(request.name().trim());
        routine.setDescription(request.description());
        if (request.exerciseIds() != null) {
            routine.getExerciseIds().addAll(request.exerciseIds());
        }

        return RoutineResponse.fromEntity(routineRepository.save(routine));
    }

    @Transactional(readOnly = true)
    public RoutineResponse getRoutineById(UUID id) {
        return RoutineResponse.fromEntity(findOwned(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<RoutineResponse> getRoutinesByUser(UUID userId, Pageable pageable) {
        SecurityUtils.requireOwner(userId);
        Page<RoutineResponse> page = routineRepository
                .findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId, pageable)
                .map(RoutineResponse::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional
    public RoutineResponse updateRoutine(UUID id, @Valid RoutineUpdateRequest request) {
        Routine routine = findOwned(id);
        checkNoDuplicates(request.exerciseIds());
        checkExercisesAccessible(request.exerciseIds(), routine.getUserId());

        routine.setName(request.name().trim());
        routine.setDescription(request.description());

        // La PK de routine_exercises es (routine_id, exercise_id): se vacía y se
        // hace flush antes de reinsertar para que un cambio de orden no choque con ella.
        routine.getExerciseIds().clear();
        routineRepository.saveAndFlush(routine);
        if (request.exerciseIds() != null) {
            routine.getExerciseIds().addAll(request.exerciseIds());
        }

        return RoutineResponse.fromEntity(routineRepository.save(routine));
    }

    // Borrado lógico: se rellena deleted_at (la tabla lo prevé para la sincronización)
    @Transactional
    public void deleteRoutine(UUID id) {
        Routine routine = findOwned(id);
        routine.setDeletedAt(Instant.now());
        routineRepository.save(routine);
    }

    private Routine findActive(UUID id) {
        return routineRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + id));
    }

    // Busca la rutina y comprueba que es del usuario autenticado
    private Routine findOwned(UUID id) {
        Routine routine = findActive(id);
        SecurityUtils.requireOwner(routine.getUserId());
        return routine;
    }

    // Los ejercicios deben existir y ser del catálogo oficial o del propio usuario
    private void checkExercisesAccessible(List<UUID> exerciseIds, UUID userId) {
        if (exerciseIds == null || exerciseIds.isEmpty()) return;

        List<Exercise> found = exerciseRepository.findAllById(exerciseIds);
        if (found.size() != new HashSet<>(exerciseIds).size()) {
            throw new ResourceNotFoundException("Alguno de los ejercicios indicados no existe");
        }
        for (Exercise exercise : found) {
            if (exercise.getDeletedAt() != null) {
                throw new ResourceNotFoundException("Ejercicio no encontrado con id: " + exercise.getId());
            }
            if (exercise.getUserId() != null && !exercise.getUserId().equals(userId)) {
                throw new ForbiddenException("No puedes usar el ejercicio de otro usuario: " + exercise.getId());
            }
        }
    }

    private void checkNoDuplicates(List<UUID> exerciseIds) {
        if (exerciseIds != null && new HashSet<>(exerciseIds).size() != exerciseIds.size()) {
            throw new ConflictException("La rutina no puede repetir un mismo ejercicio");
        }
    }
}