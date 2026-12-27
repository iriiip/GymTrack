package com.gymtrack.api.repository;

import com.gymtrack.api.model.Routine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoutineRepository extends JpaRepository<Routine, UUID> {
    // Solo rutinas no borradas (borrado lógico con deleted_at)
    Optional<Routine> findByIdAndDeletedAtIsNull(UUID id);

    List<Routine> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID userId);

    Page<Routine> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID userId, Pageable pageable);
}