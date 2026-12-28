package com.gymtrack.api;

import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.PerformedSet;
import com.gymtrack.api.model.Routine;
import com.gymtrack.api.model.User;
import com.gymtrack.api.model.WorkoutSession;
import com.gymtrack.api.repository.*;
import com.gymtrack.api.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Necesita PostgreSQL en marcha, con las mismas variables de entorno que la aplicación.
// Crea sus propios datos y los borra al terminar.
@SpringBootTest
@AutoConfigureMockMvc
class DashboardIntegrationTest {
    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    @Autowired MockMvc mvc;
    @Autowired JwtService jwtService;
    @Autowired UserRepository userRepository;
    @Autowired ExerciseRepository exerciseRepository;
    @Autowired RoutineRepository routineRepository;
    @Autowired WorkoutSessionRepository sessionRepository;
    @Autowired PerformedSetRepository setRepository;
    @Autowired JdbcTemplate jdbc;

    UUID ana = UUID.randomUUID();
    UUID luis = UUID.randomUUID();
    UUID exercise = UUID.randomUUID();
    Instant monday = LocalDate.now(MADRID).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(MADRID).toInstant();

    @BeforeEach
    void setUp() {
        for (UUID id : new UUID[]{ana, luis}) {
            User user = new User();
            user.setId(id);
            user.setEmail(id + "@test.com");
            user.setPassword("x");
            user.setName("Test");
            userRepository.save(user);
        }
        Exercise e = new Exercise();
        e.setId(exercise);
        e.setName("Press banca");
        e.setMuscleGroup("Pecho");
        exerciseRepository.save(e);
    }

    @AfterEach
    void cleanUp() {
        for (UUID user : new UUID[]{ana, luis}) {
            jdbc.update("delete from workout_sessions where user_id = ?", user);
            jdbc.update("delete from routines where user_id = ?", user);
            jdbc.update("delete from users where id = ?", user);
        }
        jdbc.update("delete from exercises where id = ?", exercise);
    }

    @Test
    @DisplayName("Un usuario nuevo recibe ceros, no un error")
    void newUserGetsZeros() throws Exception {
        dashboard(ana)
                .andExpect(jsonPath("$.week.workouts").value(0))
                .andExpect(jsonPath("$.total.minutes").value(0))
                .andExpect(jsonPath("$.total.volumeKg").value(0))
                .andExpect(jsonPath("$.lastWorkout").isEmpty());
    }

    @Test
    @DisplayName("Separa esta semana del total: el lunes a las 00:00 cuenta, y un segundo antes no")
    void separatesWeekFromTotal() throws Exception {
        UUID routine = routine("Pecho");
        UUID thisWeek = session(ana, routine, monday, 60);
        set(thisWeek, "60.50", 10, true);
        set(thisWeek, "20.00", 5, true);
        set(session(ana, null, monday.minusSeconds(1), 30), "100", 1, true);

        dashboard(ana)
                .andExpect(jsonPath("$.week.workouts").value(1))
                .andExpect(jsonPath("$.week.minutes").value(60))
                .andExpect(jsonPath("$.week.volumeKg").value(705.0))
                .andExpect(jsonPath("$.total.workouts").value(2))
                .andExpect(jsonPath("$.total.minutes").value(90))
                .andExpect(jsonPath("$.total.volumeKg").value(805.0))
                .andExpect(jsonPath("$.lastWorkout.sessionId").value(thisWeek.toString()))
                .andExpect(jsonPath("$.lastWorkout.routineName").value("Pecho"))
                .andExpect(jsonPath("$.lastWorkout.minutes").value(60))
                .andExpect(jsonPath("$.lastWorkout.volumeKg").value(705.0));
    }

    @Test
    @DisplayName("No cuenta series sin completar, series borradas ni entrenamientos en marcha")
    void ignoresUnfinishedAndDeletedData() throws Exception {
        UUID done = session(ana, null, monday, 45);
        set(done, "50", 10, true);
        set(done, "999", 10, false);
        UUID deletedSet = set(done, "888", 10, true);
        set(session(ana, null, monday.plusSeconds(60), null), "777", 10, true);

        mvc.perform(delete("/api/performed-sets/" + deletedSet).header("Authorization", token(ana)))
                .andExpect(status().is2xxSuccessful());

        dashboard(ana)
                .andExpect(jsonPath("$.week.workouts").value(1))
                .andExpect(jsonPath("$.week.volumeKg").value(500.0))
                .andExpect(jsonPath("$.lastWorkout.sessionId").value(done.toString()))
                .andExpect(jsonPath("$.lastWorkout.volumeKg").value(500.0));
    }

    @Test
    @DisplayName("Un entrenamiento borrado desaparece del dashboard")
    void deletedWorkoutDisappears() throws Exception {
        UUID session = session(ana, null, monday, 45);
        set(session, "50", 10, true);

        mvc.perform(delete("/api/workout-sessions/" + session).header("Authorization", token(ana)))
                .andExpect(status().is2xxSuccessful());

        dashboard(ana)
                .andExpect(jsonPath("$.total.workouts").value(0))
                .andExpect(jsonPath("$.total.volumeKg").value(0))
                .andExpect(jsonPath("$.lastWorkout").isEmpty());
    }

    @Test
    @DisplayName("Cada usuario ve solo lo suyo")
    void usersOnlySeeTheirOwnData() throws Exception {
        set(session(ana, null, monday, 45), "50", 10, true);
        dashboard(luis).andExpect(jsonPath("$.total.workouts").value(0)).andExpect(jsonPath("$.total.volumeKg").value(0));
    }

    @Test
    @DisplayName("La semana depende de la zona horaria del móvil")
    void weekDependsOnTimeZone() throws Exception {
        // Kiritimati va 14 horas por delante de UTC: allí el lunes empieza antes que en Madrid
        ZoneId zone = ZoneId.of("Pacific/Kiritimati");
        Instant start = LocalDate.now(zone).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(zone).toInstant();
        session(ana, null, start, 10);
        session(ana, null, start.minusSeconds(1), 10);

        mvc.perform(get("/api/dashboard").param("zone", zone.getId()).header("Authorization", token(ana)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.week.workouts").value(1));
    }

    @Test
    @DisplayName("Sin token, 401; con una zona que no existe, 400")
    void invalidRequests() throws Exception {
        mvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/dashboard").param("zone", "Marte/Base").header("Authorization", token(ana)))
                .andExpect(status().isBadRequest());
    }

    // ---- Ayudas ----

    private ResultActions dashboard(UUID user) throws Exception {
        return mvc.perform(get("/api/dashboard").header("Authorization", token(user))).andExpect(status().isOk());
    }

    private String token(UUID user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    private UUID routine(String name) {
        Routine routine = new Routine();
        routine.setId(UUID.randomUUID());
        routine.setUserId(ana);
        routine.setName(name);
        return routineRepository.save(routine).getId();
    }

    // minutes null = entrenamiento en marcha
    private UUID session(UUID user, UUID routine, Instant start, Integer minutes) {
        WorkoutSession session = new WorkoutSession();
        session.setId(UUID.randomUUID());
        session.setUserId(user);
        session.setRoutineId(routine);
        session.setStartedAt(start);
        session.setFinishedAt(minutes == null ? null : start.plus(Duration.ofMinutes(minutes)));
        return sessionRepository.save(session).getId();
    }

    private UUID set(UUID session, String weight, int reps, boolean completed) {
        return setRepository.save(new PerformedSet(UUID.randomUUID(), session, exercise, 1,
                new BigDecimal(weight), reps, completed)).getId();
    }
}
