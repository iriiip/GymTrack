package com.gymtrack.api.repository;

import com.gymtrack.api.model.Routine;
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
public interface RoutineRepository extends JpaRepository<Routine, UUID> {
    // Solo rutinas no borradas (borrado lógico con deleted_at)
    Optional<Routine> findByIdAndDeletedAtIsNull(UUID id);

    List<Routine> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID userId);

    // ---- Sincronización ----

    // Bloquea la fila hasta el final de la transacción, para que dos móviles no la cambien a la vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Routine e where e.id = :id")
    Optional<Routine> findByIdForUpdate(UUID id);

    // Todo lo que ha cambiado desde una fecha, incluido lo borrado
    List<Routine> findByUserIdAndUpdatedAtGreaterThanEqual(UUID userId, Instant since);
}
