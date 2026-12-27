package com.gymtrack.api.service;

import com.gymtrack.api.dto.workoutSession.WorkoutSessionResponse;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionUpdateRequest;
import com.gymtrack.api.dto.workoutSession.WorkoutSessionCreateRequest;
import com.gymtrack.api.exception.ConflictException;
import com.gymtrack.api.exception.ResourceNotFoundException;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.PerformedSetRepository;
import com.gymtrack.api.repository.RoutineRepository;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.repository.WorkoutSessionRepository;
import com.gymtrack.api.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class WorkoutSessionService {
    private final WorkoutSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final RoutineRepository routineRepository;
    private final PerformedSetRepository performedSetRepository;

    public WorkoutSessionService(WorkoutSessionRepository sessionRepository,
                                 UserRepository userRepository,
                                 RoutineRepository routineRepository,
                                 PerformedSetRepository performedSetRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.routineRepository = routineRepository;
        this.performedSetRepository = performedSetRepository;
    }

    @Transactional
    public WorkoutSessionResponse createSession(WorkoutSessionCreateRequest request) {
        SecurityUtils.requireOwner(request.userId());
        if (!userRepository.existsById(request.userId())) {
            throw new ResourceNotFoundException("Usuario no encontrado con id: " + request.userId());
        }
        if (sessionRepository.existsById(request.id())) {
            throw new ConflictException("Ya existe una sesión con el id: " + request.id());
        }
        if (request.routineId() != null) {
            checkRoutineBelongsToUser(request.routineId(), request.userId());
        }

        WorkoutSession session = new WorkoutSession();
        session.setId(request.id());
        session.setUserId(request.userId());
        session.setRoutineId(request.routineId());
        session.setStartedAt(request.startedAt());
        session.setNotes(request.notes());

        return WorkoutSessionResponse.fromEntity(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public WorkoutSessionResponse getSessionById(UUID id) {
        return WorkoutSessionResponse.fromEntity(findSession(id));
    }

    @Transactional(readOnly = true)
    public List<WorkoutSessionResponse> getSessionsByUser(UUID userId) {
        SecurityUtils.requireOwner(userId);
        return sessionRepository.findByUserIdAndDeletedAtIsNullOrderByStartedAtDesc(userId)
                .stream()
                .map(WorkoutSessionResponse::fromEntity)
                .toList();
    }

    @Transactional
    public WorkoutSessionResponse updateSession(UUID id, @Valid WorkoutSessionUpdateRequest request) {
        WorkoutSession session = findSession(id);
        session.setStartedAt(request.startedAt());
        session.setFinishedAt(request.finishedAt());
        session.setNotes(request.notes());
        return WorkoutSessionResponse.fromEntity(sessionRepository.saveAndFlush(session));
    }

    // Marca la sesión como terminada ahora mismo (botón "Finalizar entrenamiento")
    @Transactional
    public WorkoutSessionResponse finishSession(UUID id) {
        WorkoutSession session = findSession(id);
        if (session.getFinishedAt() != null) {
            throw new ConflictException("La sesión ya está finalizada: " + id);
        }
        Instant now = Instant.now();
        if (now.isBefore(session.getStartedAt())){
            throw new ConflictException("La session no puede finalizar antes de su inicio: " + id);
        }
        session.setFinishedAt(now);
        return WorkoutSessionResponse.fromEntity(sessionRepository.saveAndFlush(session));
    }

    // Borrado lógico de la sesión y de sus series, para que los demás dispositivos se enteren
    @Transactional
    public void deleteSession(UUID id) {
        WorkoutSession session = findSession(id);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        session.setDeletedAt(now);
        sessionRepository.save(session);
        performedSetRepository.softDeleteBySessionId(id, now);
    }

    // Busca la sesión y comprueba que es del usuario autenticado
    private WorkoutSession findSession(UUID id) {
        WorkoutSession session = sessionRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sesión no encontrada con id: " + id));
        SecurityUtils.requireOwner(session.getUserId());
        return session;
    }

    private void checkRoutineBelongsToUser(UUID routineId, UUID userId) {
        Routine routine = routineRepository.findByIdAndDeletedAtIsNull(routineId)
                .orElseThrow(() -> new ResourceNotFoundException("Rutina no encontrada con id: " + routineId));
        if (!routine.getUserId().equals(userId)) {
            throw new ConflictException("La rutina no pertenece al usuario indicado");
        }
    }
}
