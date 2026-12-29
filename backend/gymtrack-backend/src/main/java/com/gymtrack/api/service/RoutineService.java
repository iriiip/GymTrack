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

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/**
 * Reglas de negocio de las rutinas.
 *
 * <p>Antes de leer o cambiar una rutina, comprueba que es del usuario autenticado. Las rutinas borradas
 * se tratan como si no existieran.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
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

    /**
     * Crea una rutina con sus ejercicios en el orden recibido.
     *
     * @param request datos de la rutina, con el id generado por la app
     * @return rutina creada
     * @throws ForbiddenException        si la rutina es para otro usuario o usa un ejercicio ajeno
     * @throws ResourceNotFoundException si no existe el usuario o alguno de los ejercicios
     * @throws ConflictException         si el id ya está usado o hay ejercicios repetidos
     */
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

    /**
     * Busca una rutina del usuario autenticado.
     *
     * @param id id de la rutina
     * @return rutina encontrada
     * @throws ResourceNotFoundException si no existe o está borrada
     * @throws ForbiddenException        si es de otro usuario
     */
    @Transactional(readOnly = true)
    public RoutineResponse getRoutineById(UUID id) {
        return RoutineResponse.fromEntity(findOwned(id));
    }

    /**
     * Lista las rutinas no borradas de un usuario.
     *
     * @param userId id del usuario; debe ser el autenticado
     * @return rutinas, de la modificada más recientemente a la más antigua
     * @throws ForbiddenException si se piden las de otro usuario
     */
    @Transactional(readOnly = true)
    public List<RoutineResponse> getRoutinesByUser(UUID userId) {
        SecurityUtils.requireOwner(userId);
        return routineRepository.findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId)
                .stream()
                .map(RoutineResponse::fromEntity)
                .toList();
    }

    /**
     * Cambia los datos de una rutina. La lista de ejercicios sustituye entera a la anterior.
     *
     * @param id      id de la rutina
     * @param request nombre, descripción y ejercicios nuevos
     * @return rutina actualizada
     * @throws ResourceNotFoundException si no existe la rutina o alguno de los ejercicios
     * @throws ForbiddenException        si la rutina o algún ejercicio es de otro usuario
     * @throws ConflictException         si hay ejercicios repetidos
     */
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
        // Cambiar solo la lista no dispara @PreUpdate, y la sincronización necesita la fecha nueva
        routine.setUpdatedAt(Instant.now());
        routineRepository.saveAndFlush(routine);
        if (request.exerciseIds() != null) {
            routine.getExerciseIds().addAll(request.exerciseIds());
        }

        return RoutineResponse.fromEntity(routineRepository.save(routine));
    }

    /**
     * Borra una rutina con un borrado lógico.
     *
     * <p>Rellena {@code deletedAt} en vez de quitar la fila. Si la fila desapareciera, no habría forma de
     * avisar a los demás dispositivos del usuario de que se borró.
     *
     * @param id id de la rutina
     * @throws ResourceNotFoundException si no existe o ya estaba borrada
     * @throws ForbiddenException        si es de otro usuario
     */
    @Transactional
    public void deleteRoutine(UUID id) {
        Routine routine = findOwned(id);
        routine.setDeletedAt(Instant.now());
        routineRepository.save(routine);
    }

    /** Busca una rutina que no esté borrada. */
    private Routine findActive(UUID id) {
        return routineRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + id));
    }

    /** Busca una rutina no borrada y comprueba que es del usuario autenticado. */
    private Routine findOwned(UUID id) {
        Routine routine = findActive(id);
        SecurityUtils.requireOwner(routine.getUserId());
        return routine;
    }

    /** Comprueba que los ejercicios existen y que son del catálogo oficial o del propio usuario. */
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

    /** Comprueba que la rutina no repite ningún ejercicio. */
    private void checkNoDuplicates(List<UUID> exerciseIds) {
        if (exerciseIds != null && new HashSet<>(exerciseIds).size() != exerciseIds.size()) {
            throw new ConflictException("La rutina no puede repetir un mismo ejercicio");
        }
    }
}