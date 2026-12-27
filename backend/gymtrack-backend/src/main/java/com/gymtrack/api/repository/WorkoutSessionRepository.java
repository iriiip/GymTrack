
package com.gymtrack.api.repository;

import com.gymtrack.api.model.WorkoutSession;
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
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, UUID> {

    // Solo sesiones no borradas (borrado lógico con deleted_at)
    Optional<WorkoutSession> findByIdAndDeletedAtIsNull(UUID id);

    // Historial de un usuario: de la sesión más reciente a la más antigua (HU-09)
    List<WorkoutSession> findByUserIdAndDeletedAtIsNullOrderByStartedAtDesc(UUID userId);

    // ---- Sincronización ----

    // Bloquea la fila hasta el final de la transacción, para que dos móviles no la cambien a la vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from WorkoutSession e where e.id = :id")
    Optional<WorkoutSession> findByIdForUpdate(UUID id);

    // Todo lo que ha cambiado desde una fecha, incluido lo borrado
    List<WorkoutSession> findByUserIdAndUpdatedAtGreaterThanEqual(UUID userId, Instant since);
}
