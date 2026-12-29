
package com.gymtrack.api.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Sesión de entrenamiento: un entrenamiento concreto de un usuario, en una fecha.
 *
 * <p>Se guarda en la tabla {@code workout_sessions}. Mientras {@code finishedAt} es {@code null}, el
 * entrenamiento sigue en curso. El borrado es lógico, igual que en {@link Routine}.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Entity
@Table(name = "workout_sessions")
public class WorkoutSession {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    // Puede ser null: la sesión se puede hacer sin rutina, o la rutina se borró (ON DELETE SET NULL)
    @Column(name = "routine_id")
    private UUID routineId;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;
    @Column(name = "finished_at")
    private Instant finishedAt;
    @Column(name = "notes")
    private String notes;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Borrado lógico: si tiene fecha, la sesión está borrada (lo necesita la sincronización)
    @Column(name = "deleted_at")
    private Instant deletedAt;

    public WorkoutSession() {
    }

    /** Rellena la fecha de modificación justo antes de guardar la sesión por primera vez. */
    @PrePersist
    protected void onCreate() {
        if (this.updatedAt == null) this.updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    /** Actualiza la fecha de modificación antes de cada cambio. La sincronización la usa como versión. */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getRoutineId() { return routineId; }
    public void setRoutineId(UUID routineId) { this.routineId = routineId; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }

    @Override
    public String toString() {
        return "WorkoutSession{" +
                "id=" + id +
                ", userId=" + userId +
                ", routineId=" + routineId +
                ", startedAt=" + startedAt +
                ", finishedAt=" + finishedAt +
                ", notes='" + notes + '\'' +
                ", updatedAt=" + updatedAt +
                ", deletedAt=" + deletedAt +
                '}';
    }
}
 