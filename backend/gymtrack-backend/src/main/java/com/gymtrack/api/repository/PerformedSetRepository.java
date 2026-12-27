package com.gymtrack.api.repository;

import com.gymtrack.api.model.PerformedSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PerformedSetRepository extends JpaRepository<PerformedSet, UUID> {

    List<PerformedSet> findAllBySessionIdOrderByExerciseIdAscSetNumberAsc(UUID sessionId);

    List<PerformedSet> findAllBySessionIdAndExerciseIdOrderBySetNumberAsc(UUID sessionId, UUID exerciseId);
}