package com.gymtrack.api.service;


import com.gymtrack.api.dto.routine.RoutineCreateRequest;
import com.gymtrack.api.dto.routine.RoutineResponse;
import com.gymtrack.api.dto.routine.RoutineUpdateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class RoutineService {
    private final RoutineRepository routineRepository;
    private final UserRepository userRepository;

    public RoutineService(RoutineRepository routineRepository, UserRepository userRepository) {
        this.routineRepository = routineRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RoutineResponse createRoutine(@Valid RoutineCreateRequest request) {
        if (!userRepository.existsById(request.userId())) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + request.userId());
        }
        if (routineRepository.existsById(request.id())) {
            throw new ConflictException("Ya existe una rutina con el id: " + request.id());
        }
        checkNoDuplicates(request.exerciseIds());

        // TODO: validar que todos los exerciseIds existen en la tabla exercises
//  (lanzar ResourceNotFoundException si alguno no existe) cuando esté ExerciseRepository.
//  Usar exerciseRepository.findAllById(ids) y comparar tamaños.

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
        return RoutineResponse.fromEntity(findActive(id));
    }

    @Transactional(readOnly = true)
    public List<RoutineResponse> getRoutinesByUser(UUID userId) {
        return routineRepository.findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId)
                .stream()
                .map(RoutineResponse::fromEntity)
                .toList();
    }

    @Transactional
    public RoutineResponse updateRoutine(UUID id, @Valid RoutineUpdateRequest request) {
        Routine routine = findActive(id);
        checkNoDuplicates(request.exerciseIds());

        // TODO: validar también aquí que los exerciseIds existen (ver TODO de createRoutine).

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
        Routine routine = findActive(id);
        routine.setDeletedAt(Instant.now());
        routineRepository.save(routine);
    }

    private Routine findActive(UUID id) {
        return routineRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + id));
    }

    private void checkNoDuplicates(List<UUID> exerciseIds) {
        if (exerciseIds != null && new HashSet<>(exerciseIds).size() != exerciseIds.size()) {
            throw new ConflictException("La rutina no puede repetir un mismo ejercicio");
        }
    }
}