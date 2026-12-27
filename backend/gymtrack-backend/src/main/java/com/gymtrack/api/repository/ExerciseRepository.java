package com.gymtrack.api.repository;

import com.gymtrack.api.model.Exercise;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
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

    // ---- Sincronización ----

    // Bloquea la fila hasta el final de la transacción, para que dos móviles no la cambien a la vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exercise e where e.id = :id")
    Optional<Exercise> findByIdForUpdate(UUID id);

    // Todo lo que ha cambiado desde una fecha, incluido lo borrado
    // (el catálogo oficial y los ejercicios del usuario)
    @Query("select e from Exercise e where (e.userId is null or e.userId = :userId) and e.updatedAt >= :since")
    List<Exercise> findChangedSince(UUID userId, Instant since);
}
