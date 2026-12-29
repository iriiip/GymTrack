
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

/**
 * Acceso a la tabla {@code workout_sessions}.
 *
 * <p>Spring Data crea las consultas a partir del nombre de cada método.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, UUID> {

    /**
     * Busca una sesión que no esté borrada.
     *
     * @param id id de la sesión
     * @return la sesión, o vacío si no existe o está borrada
     */
    Optional<WorkoutSession> findByIdAndDeletedAtIsNull(UUID id);

    /**
     * Devuelve el historial de un usuario (HU-09), sin las sesiones borradas.
     *
     * @param userId id del usuario
     * @return sesiones, de la más reciente a la más antigua
     */
    List<WorkoutSession> findByUserIdAndDeletedAtIsNullOrderByStartedAtDesc(UUID userId);

    // ---- Sincronización ----

    /**
     * Busca una sesión y bloquea su fila hasta el final de la transacción, para que dos móviles no la cambien a la vez.
     *
     * @param id id de la sesión
     * @return la sesión encontrada, aunque esté borrada
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from WorkoutSession e where e.id = :id")
    Optional<WorkoutSession> findByIdForUpdate(UUID id);

    /**
     * Busca todo lo que ha cambiado desde una fecha, incluido lo borrado.
     *
     * @param userId id del usuario
     * @param since  fecha desde la que se buscan cambios, incluida
     * @return sesiones creadas, modificadas o borradas desde entonces
     */
    List<WorkoutSession> findByUserIdAndUpdatedAtGreaterThanEqual(UUID userId, Instant since);
}
