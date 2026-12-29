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

/**
 * Acceso a la tabla {@code routines}.
 *
 * <p>Spring Data crea las consultas a partir del nombre de cada método.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Repository
public interface RoutineRepository extends JpaRepository<Routine, UUID> {
    /**
     * Busca una rutina que no esté borrada.
     *
     * @param id id de la rutina
     * @return la rutina, o vacío si no existe o está borrada
     */
    Optional<Routine> findByIdAndDeletedAtIsNull(UUID id);

    /**
     * Lista las rutinas no borradas de un usuario.
     *
     * @param userId id del usuario
     * @return rutinas, de la modificada más recientemente a la más antigua
     */
    List<Routine> findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID userId);

    // ---- Sincronización ----

    /**
     * Busca una rutina y bloquea su fila hasta el final de la transacción, para que dos móviles no la cambien a la vez.
     *
     * @param id id de la rutina
     * @return la rutina encontrada, aunque esté borrada
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Routine e where e.id = :id")
    Optional<Routine> findByIdForUpdate(UUID id);

    /**
     * Busca todo lo que ha cambiado desde una fecha, incluido lo borrado.
     *
     * @param userId id del usuario
     * @param since  fecha desde la que se buscan cambios, incluida
     * @return rutinas creadas, modificadas o borradas desde entonces
     */
    List<Routine> findByUserIdAndUpdatedAtGreaterThanEqual(UUID userId, Instant since);
}
