package com.gymtrack.api.model;


import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Rutina de entrenamiento de un usuario: un nombre y una lista ordenada de ejercicios.
 *
 * <p>Se guarda en la tabla {@code routines}. El id lo genera la app, y el borrado es lógico: una rutina
 * con {@code deletedAt} está borrada, aunque su fila siga en la tabla.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@Entity
@Table(name = "routines")
public class Routine {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "description")
    private String description;

    // Tabla routine_exercises (N:M con orden). Se guarda solo el id del ejercicio
    // para no depender de la entidad Exercise, que llevará otra persona del equipo.
    @ElementCollection
    @CollectionTable(name = "routine_exercises", joinColumns = @JoinColumn(name = "routine_id"))
    @OrderColumn(name = "order_index")
    @Column(name = "exercise_id", nullable = false)
    private List<UUID> exerciseIds = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;

    public Routine() {
    }

    /** Rellena las fechas de creación y modificación justo antes de guardar la rutina por primera vez. */
    @PrePersist
    protected void onCreate() {
        // PostgreSQL guarda microsegundos: se recorta para que Java y la tabla tengan la misma fecha
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        if (this.createdAt == null) this.createdAt = now;
        if (this.updatedAt == null) this.updatedAt = now;
    }

    /** Actualiza la fecha de modificación antes de cada cambio. La sincronización la usa como versión. */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<UUID> getExerciseIds() {
        return exerciseIds;
    }

    public void setExerciseIds(List<UUID> exerciseIds) {
        this.exerciseIds = exerciseIds;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    @Override
    public String toString() {
        return "Routine{" +
                "id=" + id +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", exerciseIds=" + exerciseIds +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", deletedAt=" + deletedAt +
                '}';
    }
}