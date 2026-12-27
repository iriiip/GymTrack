
package com.gymtrack.api.repository;

import com.gymtrack.api.model.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, UUID> {

    // Historial de un usuario: de la sesión más reciente a la más antigua (HU-09)
    List<WorkoutSession> findByUserIdOrderByStartedAtDesc(UUID userId);

    Page<WorkoutSession> findByUserIdOrderByStartedAtDesc(UUID userId, Pageable pageable);
}