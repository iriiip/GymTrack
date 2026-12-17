package com.gymtrack.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "routine_exercises")
@IdClass(RoutineExerciseId.class)
public class RoutineExercise {

    @Id
    @Column(name = "routine_id", nullable = false)
    private UUID routineId;

    @Id
    @Column(name = "exercise_id", nullable = false)
    private UUID exerciseId;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    public RoutineExercise() {
    }

    public RoutineExercise(UUID routineId, UUID exerciseId, Integer orderIndex) {
        this.routineId = routineId;
        this.exerciseId = exerciseId;
        this.orderIndex = orderIndex;
    }

    public UUID getRoutineId() {
        return routineId;
    }

    public void setRoutineId(UUID routineId) {
        this.routineId = routineId;
    }

    public UUID getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(UUID exerciseId) {
        this.exerciseId = exerciseId;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }
}