package com.gymtrack.api.service;


import com.gymtrack.api.dto.exercise.ExerciseCreateRequest;
import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.exercise.ExerciseUpdateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.security.SecurityUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import com.gymtrack.api.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    public ExerciseService(ExerciseRepository exerciseRepository, UserRepository userRepository) {
        this.exerciseRepository = exerciseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExerciseResponse createExercise (ExerciseCreateRequest request) {
        // Solo se pueden crear ejercicios propios (el catálogo oficial no lo crean los usuarios)
        SecurityUtils.requireOwner(request.userId());

        if (request.userId() != null && !userRepository.existsById(request.userId())) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: "+request.userId());
        }

        if (exerciseRepository.existsById(request.id())) {
            throw new ConflictException("Ya existe un ejercicio con el id: " +request.id());
        }

        String normalizedName = request.name().trim();

        if (request.userId() != null &&
                exerciseRepository.existsByNameIgnoreCaseAndUserIdAndDeletedAtIsNull(normalizedName, request.userId())) {
            throw new ConflictException("Ya tienes un ejercicio activo con el nombre: " +normalizedName);
        }

        Exercise exercise = new Exercise();
        exercise.setId(request.id());
        exercise.setUserId(request.userId());
        exercise.setName(normalizedName);
        exercise.setMuscleGroup(request.muscleGroup().trim());
        exercise.setDescription(request.description() != null ? request.description().trim() : null);
        exercise.setMediaKey(request.mediaKey() != null ? request.mediaKey().trim() : null);

        return ExerciseResponse.fromEntity(exerciseRepository.save(exercise));
    }

    @Transactional(readOnly = true)
    public ExerciseResponse getExerciseById(UUID id) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));
        // El catálogo oficial lo ve cualquiera; los personalizados, solo su dueño
        if (exercise.getUserId() != null) {
            SecurityUtils.requireOwner(exercise.getUserId());
        }
        return ExerciseResponse.fromEntity(exercise);
    }

    @Transactional(readOnly = true)
    public PageResponse<ExerciseResponse> getAllExercises(Pageable pageable) {
        return getExercisesByUser(SecurityUtils.currentUserId(), pageable);
    }

    @Transactional(readOnly = true)
    public PageResponse<ExerciseResponse> getExercisesByUser(UUID userId, Pageable pageable) {
        SecurityUtils.requireOwner(userId);
        Page<ExerciseResponse> page = exerciseRepository
                .findAccessibleByUser(userId, pageable)
                .map(ExerciseResponse::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional
    public ExerciseResponse updateExercise(UUID id, ExerciseUpdateRequest request) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));

        if (exercise.getUserId() == null) {
            throw new ConflictException("No se puede modificar un ejercicio del catálogo oficial");
        }
        SecurityUtils.requireOwner(exercise.getUserId());

        String normalizedName = request.name().trim();

        if (!exercise.getName().equalsIgnoreCase(normalizedName)
                && exerciseRepository.existsByNameIgnoreCaseAndUserIdAndDeletedAtIsNull(normalizedName, exercise.getUserId())) {
            throw new ConflictException("Ya existe otro ejercicio activo con el nombre: " +normalizedName);
        }

        exercise.setName(normalizedName);
        exercise.setMuscleGroup(request.muscleGroup().trim());
        exercise.setDescription(request.description() != null ? request.description().trim() : null);
        exercise.setMediaKey(request.mediaKey() != null ? request.mediaKey().trim() : null);

        return ExerciseResponse.fromEntity(exerciseRepository.save(exercise));
    }

    @Transactional
    public void deleteExercise(UUID id) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));

        if (exercise.getUserId() == null) {
            throw new ConflictException("No se puede eliminar un ejercicio del catálogo oficial");
        }
        SecurityUtils.requireOwner(exercise.getUserId());

        exercise.setDeletedAt(Instant.now());
        exerciseRepository.save(exercise);
    }
}
