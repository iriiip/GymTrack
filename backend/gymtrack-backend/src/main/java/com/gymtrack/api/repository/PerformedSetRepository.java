package com.gymtrack.api.repository;

import com.gymtrack.api.model.PerformedSet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PerformedSetRepository extends JpaRepository<PerformedSet, UUID> {

    // Solo series no borradas (borrado lógico con deleted_at)
    Optional<PerformedSet> findByIdAndDeletedAtIsNull(UUID id);

    List<PerformedSet> findAllBySessionIdAndDeletedAtIsNullOrderByExerciseIdAscSetNumberAsc(UUID sessionId);

    List<PerformedSet> findAllBySessionIdAndExerciseIdAndDeletedAtIsNullOrderBySetNumberAsc(UUID sessionId, UUID exerciseId);

    // ---- Sincronización ----

    // Bloquea la fila hasta el final de la transacción, para que dos móviles no la cambien a la vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from PerformedSet e where e.id = :id")
    Optional<PerformedSet> findByIdForUpdate(UUID id);

    // Todo lo que ha cambiado desde una fecha, incluido lo borrado
    // (la serie no guarda el usuario: se llega a él por su sesión)
    @Query("""
            select p from PerformedSet p join WorkoutSession s on s.id = p.sessionId
            where s.userId = :userId and p.updatedAt >= :since
            """)
    List<PerformedSet> findChangedSince(UUID userId, Instant since);

    // Al borrar una sesión se borran también sus series
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PerformedSet p set p.deletedAt = :now, p.updatedAt = :now
            where p.sessionId = :sessionId and p.deletedAt is null
            """)
    void softDeleteBySessionId(UUID sessionId, Instant now);
}
