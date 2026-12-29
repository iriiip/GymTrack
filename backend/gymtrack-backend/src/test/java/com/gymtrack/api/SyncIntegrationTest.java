package com.gymtrack.api;

import com.gymtrack.api.model.Exercise;
import com.gymtrack.api.model.User;
import com.gymtrack.api.repository.ExerciseRepository;
import com.gymtrack.api.repository.UserRepository;
import com.gymtrack.api.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Pruebas de la sincronización: hacen peticiones a la API y comprueban lo que se guarda en la base de datos.
 *
 * <p>Necesita PostgreSQL en marcha, con las mismas variables de entorno que la aplicación.
 * Crea sus propios usuarios y los borra al terminar.
 *
 * @author Usama Rajil
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
class SyncIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JsonMapper json;
    @Autowired JwtService jwtService;
    @Autowired UserRepository userRepository;
    @Autowired ExerciseRepository exerciseRepository;
    @Autowired JdbcTemplate jdbc;

    UUID ana = UUID.randomUUID();
    UUID luis = UUID.randomUUID();
    UUID catalogExercise = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        createUser(ana);
        createUser(luis);
        Exercise exercise = new Exercise();
        exercise.setId(catalogExercise);
        exercise.setName("Press banca");
        exercise.setMuscleGroup("Pecho");
        exerciseRepository.save(exercise);
    }

    @AfterEach
    void cleanUp() {
        for (UUID user : new UUID[]{ana, luis}) {
            jdbc.update("delete from workout_sessions where user_id = ?", user);
            jdbc.update("delete from routines where user_id = ?", user);
            jdbc.update("delete from exercises where user_id = ?", user);
            jdbc.update("delete from users where id = ?", user);
        }
        jdbc.update("delete from exercises where id = ?", catalogExercise);
    }

    @Test
    @DisplayName("Un entrenamiento hecho sin conexión llega completo al segundo móvil")
    void fullWorkoutReachesSecondDevice() {
        UUID exercise = UUID.randomUUID(), routine = UUID.randomUUID(), session = UUID.randomUUID(), set = UUID.randomUUID();
        JsonNode results = push(ana, """
                {"exercises":[%s],"routines":[%s],"workoutSessions":[%s],"performedSets":[%s]}
                """.formatted(exercise(exercise, null, "Fondos"), routine(routine, null, "Pecho", exercise, catalogExercise),
                session(session, null, routine, "dura"), set(set, null, session, exercise, 10)));
        assertStatuses(results, "APPLIED", "APPLIED", "APPLIED", "APPLIED");

        JsonNode pull = pull(ana, null);
        assertThat(find(pull, "exercises", exercise).get("name").asString()).isEqualTo("Fondos");
        assertThat(find(pull, "exercises", catalogExercise)).isNotNull();
        JsonNode pulledRoutine = find(pull, "routines", routine);
        assertThat(pulledRoutine.get("exerciseIds").get(0).asString()).isEqualTo(exercise.toString());
        assertThat(pulledRoutine.get("exerciseIds").get(1).asString()).isEqualTo(catalogExercise.toString());
        assertThat(find(pull, "workoutSessions", session).get("finishedAt").asString()).isEqualTo("2026-12-20T11:00:00Z");
        assertThat(find(pull, "performedSets", set).get("reps").asInt()).isEqualTo(10);
        // La versión que devuelve el push es la misma que está guardada
        assertThat(pulledRoutine.get("updatedAt")).isEqualTo(results.get(1).get("updatedAt"));
        assertThat(find(pull, "workoutSessions", session).get("updatedAt")).isEqualTo(results.get(2).get("updatedAt"));
    }

    @Test
    @DisplayName("Con la versión correcta se guarda; con una antigua, gana el servidor")
    void staleVersionIsConflict() {
        UUID routine = UUID.randomUUID();
        String v1 = version(push(ana, "{\"routines\":[" + routine(routine, null, "A") + "]}"));

        // Móvil 1 cambia la rutina partiendo de v1
        JsonNode first = push(ana, "{\"routines\":[" + routine(routine, v1, "Móvil 1") + "]}");
        assertStatuses(first, "APPLIED");
        // Móvil 2 también parte de v1, pero llega tarde
        assertStatuses(push(ana, "{\"routines\":[" + routine(routine, v1, "Móvil 2") + "]}"), "CONFLICT");

        assertThat(find(pull(ana, null), "routines", routine).get("name").asString()).isEqualTo("Móvil 1");
        // La versión que devolvió el push sirve para el siguiente cambio
        assertStatuses(push(ana, "{\"routines\":[" + routine(routine, version(first), "Otra vez") + "]}"), "APPLIED");
    }

    @Test
    @DisplayName("Repetir un envío no duplica nada, y repetir un borrado no da error")
    void retriesAreSafe() {
        UUID routine = UUID.randomUUID();
        String body = "{\"routines\":[" + routine(routine, null, "A") + "]}";
        String v1 = version(push(ana, body));
        assertStatuses(push(ana, body), "CONFLICT");
        assertThat(pull(ana, null).get("routines")).hasSize(1);

        assertStatuses(push(ana, deletion("ROUTINE", routine, v1)), "APPLIED");
        assertStatuses(push(ana, deletion("ROUTINE", routine, v1)), "APPLIED");
        // Y una rutina borrada no se puede resucitar con un cambio antiguo
        assertStatuses(push(ana, "{\"routines\":[" + routine(routine, v1, "B") + "]}"), "CONFLICT");
    }

    @Test
    @DisplayName("Al borrar una sesión, el otro móvil recibe el borrado de la sesión y de sus series")
    void deletionsReachSecondDevice() {
        UUID session = UUID.randomUUID(), set = UUID.randomUUID();
        JsonNode created = push(ana, "{\"workoutSessions\":[" + session(session, null, null, "x") + "],\"performedSets\":["
                + set(set, null, session, catalogExercise, 8) + "]}");
        String since = pull(ana, null).get("nextSince").asString();

        assertStatuses(push(ana, deletion("WORKOUT_SESSION", session, version(created))), "APPLIED");

        JsonNode pull = pull(ana, since);
        assertThat(pull.get("workoutSessions")).isEmpty();
        assertThat(pull.get("performedSets")).isEmpty();
        assertThat(pull.get("deletions").findValuesAsString("id"))
                .containsExactlyInAnyOrder(session.toString(), set.toString());
        // Un móvil nuevo no recibe borrados
        assertThat(pull(ana, null).get("deletions")).isEmpty();
        assertThat(call(ana, get("/api/workout-sessions/" + session), 404)).isNotNull();
    }

    @Test
    @DisplayName("Un cambio rechazado no impide guardar los demás")
    void rejectedItemDoesNotStopOthers() {
        UUID bad = UUID.randomUUID(), good = UUID.randomUUID();
        JsonNode results = push(ana, "{\"routines\":[" + routine(bad, null, "Mala", UUID.randomUUID()) + ","
                + routine(good, null, "Buena", catalogExercise) + "]}");
        assertStatuses(results, "REJECTED", "APPLIED");
        assertThat(pull(ana, null).get("routines").findValuesAsString("id")).containsExactly(good.toString());
    }

    @Test
    @DisplayName("Nadie puede ver, cambiar ni borrar los datos de otro usuario")
    void otherUsersDataIsProtected() {
        UUID exercise = UUID.randomUUID(), routine = UUID.randomUUID(), session = UUID.randomUUID(), set = UUID.randomUUID();
        JsonNode r = push(ana, """
                {"exercises":[%s],"routines":[%s],"workoutSessions":[%s],"performedSets":[%s]}
                """.formatted(exercise(exercise, null, "Fondos"), routine(routine, null, "Pecho"),
                session(session, null, null, "x"), set(set, null, session, catalogExercise, 5)));
        String e = r.get(0).get("updatedAt").asString(), ro = r.get(1).get("updatedAt").asString(),
                s = r.get(2).get("updatedAt").asString(), p = r.get(3).get("updatedAt").asString();

        assertStatuses(push(luis, """
                {"exercises":[%s],"routines":[%s],"workoutSessions":[%s],"performedSets":[%s,%s]}
                """.formatted(exercise(exercise, e, "Robado"), routine(routine, ro, "Robada"), session(session, s, null, "y"),
                set(set, p, session, catalogExercise, 1), set(UUID.randomUUID(), null, session, catalogExercise, 1))),
                "REJECTED", "REJECTED", "REJECTED", "REJECTED", "REJECTED");
        assertStatuses(push(luis, deletion("ROUTINE", routine, ro)), "REJECTED");
        assertStatuses(push(luis, deletion("PERFORMED_SET", set, p)), "REJECTED");
        assertStatuses(push(luis, deletion("EXERCISE", catalogExercise, e)), "REJECTED");

        JsonNode pull = pull(luis, null);
        assertThat(pull.get("routines")).isEmpty();
        assertThat(pull.get("workoutSessions")).isEmpty();
        assertThat(pull.get("performedSets")).isEmpty();
        assertThat(find(pull, "exercises", exercise)).isNull();
        assertThat(find(pull(ana, null), "routines", routine).get("name").asString()).isEqualTo("Pecho");
    }

    @Test
    @DisplayName("El entrenamiento no se pierde si su rutina o su ejercicio se borraron en otro móvil")
    void workoutSurvivesDeletedRoutineAndExercise() {
        UUID exercise = UUID.randomUUID(), routine = UUID.randomUUID(), session = UUID.randomUUID(), set = UUID.randomUUID();
        JsonNode r = push(ana, "{\"exercises\":[" + exercise(exercise, null, "Fondos") + "],\"routines\":["
                + routine(routine, null, "Pecho", exercise) + "]}");
        push(ana, deletion("ROUTINE", routine, r.get(1).get("updatedAt").asString()));
        push(ana, deletion("EXERCISE", exercise, r.get(0).get("updatedAt").asString()));

        assertStatuses(push(ana, "{\"workoutSessions\":[" + session(session, null, routine, "x") + "],\"performedSets\":["
                + set(set, null, session, exercise, 8) + "]}"), "APPLIED", "APPLIED");
        assertThat(find(pull(ana, null), "workoutSessions", session).get("routineId").isNull()).isTrue();
    }

    @Test
    @DisplayName("Los cambios hechos con los endpoints normales también se sincronizan")
    void normalEndpointsAreSynced() {
        UUID routine = UUID.randomUUID(), other = UUID.randomUUID();
        push(ana, "{\"exercises\":[" + exercise(other, null, "Fondos") + "],\"routines\":["
                + routine(routine, null, "Pecho", catalogExercise, other) + "]}");
        String before = find(pull(ana, null), "routines", routine).get("updatedAt").asString();

        // Solo cambia el orden de los ejercicios
        String put = "{\"name\":\"Pecho\",\"exerciseIds\":[\"%s\",\"%s\"]}".formatted(other, catalogExercise);
        JsonNode response = call(ana, put("/api/routines/" + routine).contentType(MediaType.APPLICATION_JSON).content(put), 200);
        JsonNode pulled = find(pull(ana, null), "routines", routine);
        assertThat(pulled.get("updatedAt").asString()).isNotEqualTo(before).isEqualTo(response.get("updatedAt").asString());
        assertThat(pulled.get("exerciseIds").get(0).asString()).isEqualTo(other.toString());

        // Quitar un ejercicio con el endpoint de routine_exercises también cambia la rutina
        call(ana, delete("/api/routine-exercises/routine/" + routine + "/exercise/" + catalogExercise), 204);
        assertThat(find(pull(ana, null), "routines", routine).get("updatedAt")).isNotEqualTo(pulled.get("updatedAt"));
    }

    @Test
    @DisplayName("Si llegan varios envíos iguales a la vez, solo se guarda uno")
    void simultaneousPushesAreSavedOnce() {
        for (int round = 0; round < 10; round++) {
            String body = "{\"routines\":[" + routine(UUID.randomUUID(), null, "A") + "]}";
            List<String> statuses = IntStream.range(0, 4).parallel()
                    .mapToObj(i -> push(ana, body).get(0).get("status").asString()).toList();
            assertThat(statuses).containsExactlyInAnyOrder("APPLIED", "CONFLICT", "CONFLICT", "CONFLICT");
        }
    }

    @Test
    @DisplayName("Sin token, 401; con datos incorrectos, 400")
    void invalidRequests() throws Exception {
        assertThat(mvc.perform(get("/api/sync/pull")).andReturn().getResponse().getStatus()).isEqualTo(401);
        call(ana, post("/api/sync/push").contentType(MediaType.APPLICATION_JSON)
                .content("{\"routines\":[" + routine(UUID.randomUUID(), null, " ") + "]}"), 400);
    }

    // ---- Ayudas ----

    private void createUser(UUID id) {
        User user = new User();
        user.setId(id);
        user.setEmail(id + "@test.com");
        user.setPassword("x");
        user.setName("Test");
        userRepository.save(user);
    }

    private JsonNode push(UUID user, String body) {
        return call(user, post("/api/sync/push").contentType(MediaType.APPLICATION_JSON).content(body), 200).get("results");
    }

    private JsonNode pull(UUID user, String since) {
        MockHttpServletRequestBuilder request = get("/api/sync/pull");
        return call(user, since == null ? request : request.param("since", since), 200);
    }

    private JsonNode call(UUID user, MockHttpServletRequestBuilder request, int expectedStatus) {
        try {
            var response = mvc.perform(request.header("Authorization", "Bearer " + jwtService.generateToken(user)))
                    .andReturn().getResponse();
            assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(expectedStatus);
            String content = response.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
            return content.isEmpty() ? null : json.readTree(content);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void assertStatuses(JsonNode results, String... expected) {
        assertThat(results.findValuesAsString("status")).as(results.toString()).containsExactly(expected);
    }

    private String version(JsonNode results) {
        return results.get(0).get("updatedAt").asString();
    }

    private JsonNode find(JsonNode pull, String list, UUID id) {
        for (JsonNode node : pull.get(list)) {
            if (node.get("id").asString().equals(id.toString())) return node;
        }
        return null;
    }

    private String quoted(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    private String exercise(UUID id, String base, String name) {
        return "{\"id\":\"%s\",\"baseUpdatedAt\":%s,\"name\":\"%s\",\"muscleGroup\":\"Pecho\"}".formatted(id, quoted(base), name);
    }

    private String routine(UUID id, String base, String name, UUID... exercises) {
        String ids = String.join(",", java.util.Arrays.stream(exercises).map(this::quoted).toList());
        return "{\"id\":\"%s\",\"baseUpdatedAt\":%s,\"name\":\"%s\",\"exerciseIds\":[%s]}".formatted(id, quoted(base), name, ids);
    }

    private String session(UUID id, String base, UUID routine, String notes) {
        return """
                {"id":"%s","baseUpdatedAt":%s,"routineId":%s,"startedAt":"2026-12-20T10:00:00Z","finishedAt":"2026-12-20T11:00:00Z","notes":"%s"}
                """.formatted(id, quoted(base), quoted(routine), notes);
    }

    private String set(UUID id, String base, UUID session, UUID exercise, int reps) {
        return """
                {"id":"%s","baseUpdatedAt":%s,"sessionId":"%s","exerciseId":"%s","setNumber":1,"weightKg":60.5,"reps":%d,"isCompleted":true}
                """.formatted(id, quoted(base), session, exercise, reps);
    }

    private String deletion(String type, UUID id, String base) {
        return "{\"deletions\":[{\"type\":\"%s\",\"id\":\"%s\",\"baseUpdatedAt\":%s}]}".formatted(type, id, quoted(base));
    }
}
