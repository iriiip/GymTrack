
package com.gymtrack.api.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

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

    public WorkoutSession() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.updatedAt == null) this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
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
                '}';
    }
}
 