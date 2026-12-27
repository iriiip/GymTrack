package com.gymtrack.api.repository;

import com.gymtrack.api.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {
    Optional<Exercise> findByIdAndDeletedAtIsNull(UUID id);

    // Lista todos los ejercicios activos (tanto oficiales como de usuarios)
    List<Exercise> findByDeletedAtIsNullOrderByNameAsc();

    // Para listar catálogo oficial + ejercicios propios de un usuario
    List<Exercise> findByUserIdIsNullAndDeletedAtIsNullOrUserIdAndDeletedAtIsNullOrderByNameAsc(UUID userId);


    boolean existsByNameIgnoreCaseAndUserIdAndDeletedAtIsNull(String name, UUID id);

    @Query("""
        SELECT e FROM Exercise e
        WHERE e.deletedAt IS NULL
          AND (e.userId IS NULL OR e.userId = :userId)
        ORDER BY e.name ASC
        """)
    Page<Exercise> findAccessibleByUser(@Param("userId") UUID userId, Pageable pageable);
}
