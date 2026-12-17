package com.gymtrack.api.repository;

import com.gymtrack.api.model.RoutineExercise;
import com.gymtrack.api.model.RoutineExerciseId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoutineExerciseRepository extends JpaRepository<RoutineExercise, RoutineExerciseId> {

    List<RoutineExercise> findAllByRoutineIdOrderByOrderIndexAsc(UUID routineId);
}