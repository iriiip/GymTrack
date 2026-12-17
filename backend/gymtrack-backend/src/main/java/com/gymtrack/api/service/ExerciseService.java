package com.gymtrack.api.service;


import com.gymtrack.api.dto.exercise.ExerciseCreateRequest;
import com.gymtrack.api.dto.exercise.ExerciseResponse;
import com.gymtrack.api.dto.exercise.ExerciseUpdateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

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
        return ExerciseResponse.fromEntity(exercise);
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse> getAllExercises() {
        return exerciseRepository.findByDeletedAtIsNullOrderByNameAsc()
                .stream()
                .map(ExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse> getExercisesByUser(UUID userId) {
        return exerciseRepository.findByUserIdIsNullAndDeletedAtIsNullOrUserIdAndDeletedAtIsNullOrderByNameAsc(userId)
                .stream()
                .map(ExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ExerciseResponse updateExercise(UUID id, ExerciseUpdateRequest request) {
        Exercise exercise = exerciseRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ejercicio no encontrado con id: " + id));

        if (exercise.getUserId() == null) {
            throw new ConflictException("No se puede modificar un ejercicio del catálogo oficial");
        }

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

        exercise.setDeletedAt(Instant.now());
        exerciseRepository.save(exercise);
    }
}
