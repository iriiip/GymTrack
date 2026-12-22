package com.gymtrack.api.service;

import com.gymtrack.api.dto.routineexercise.RoutineExerciseCreateRequest;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseResponse;
import com.gymtrack.api.dto.routineexercise.RoutineExerciseUpdateRequest;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.RoutineExercise;
import com.gymtrack.api.model.RoutineExerciseId;
import com.gymtrack.api.repository.RoutineExerciseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class RoutineExerciseService {

    private final RoutineExerciseRepository routineExerciseRepository;

    public RoutineExerciseService(RoutineExerciseRepository routineExerciseRepository) {
        this.routineExerciseRepository = routineExerciseRepository;
    }

    @Transactional(readOnly = true)
    public List<RoutineExerciseResponse> findAll() {
        return routineExerciseRepository.findAll()
                .stream()
                .map(RoutineExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoutineExerciseResponse> findByRoutineId(UUID routineId) {
        return routineExerciseRepository.findAllByRoutineIdOrderByOrderIndexAsc(routineId)
                .stream()
                .map(RoutineExerciseResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoutineExerciseResponse findById(UUID routineId, UUID exerciseId) {
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        RoutineExercise entity = routineExerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId));
        return RoutineExerciseResponse.fromEntity(entity);
    }

    @Transactional
    public RoutineExerciseResponse create(RoutineExerciseCreateRequest request) {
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
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        RoutineExercise entity = routineExerciseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId));

        entity.setOrderIndex(request.orderIndex());
        return RoutineExerciseResponse.fromEntity(routineExerciseRepository.save(entity));
    }

    @Transactional
    public void delete(UUID routineId, UUID exerciseId) {
        RoutineExerciseId id = new RoutineExerciseId(routineId, exerciseId);
        if (!routineExerciseRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "RoutineExercise not found for routineId: " + routineId + " and exerciseId: " + exerciseId);
        }
        routineExerciseRepository.deleteById(id);
    }
}