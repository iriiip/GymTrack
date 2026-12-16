package com.gymtrack.api.dto.workout_session;

import com.gymtrack.api.model.WorkoutSession;

import java.time.Instant;
import java.util.UUID;

public record WorkoutSessionResponse(
        UUID id,
        UUID userId,
        UUID routineId,
        Instant startedAt,
        Instant finishedAt,
        String notes,
        Instant updatedAt
) {
    public static WorkoutSessionResponse fromEntity(WorkoutSession session) {
        return new WorkoutSessionResponse(
                session.getId(),
                session.getUserId(),
                session.getRoutineId(),
                session.getStartedAt(),
                session.getFinishedAt(),
                session.getNotes(),
                session.getUpdatedAt()
        );
    }
}
