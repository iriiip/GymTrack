-- ============================================================================
-- V3__seed_initial_data.sql
-- Seed inicial para todas las tablas
-- ============================================================================

-- 1. Ejercicios oficiales del catálogo (user_id = NULL)
INSERT INTO exercises (id, user_id, name, muscle_group, description, media_key, deleted_at)
VALUES
    ('11111111-1111-4111-8111-111111111101', NULL, 'Press de banca con barra', 'Pecho', 'Ejercicio compuesto de empuje horizontal en banco plano.', 'bench_press_barbell', NULL),
    ('11111111-1111-4111-8111-111111111102', NULL, 'Press inclinado con mancuernas', 'Pecho', 'Trabajo de pectoral superior en banco inclinado.', 'incline_db_press', NULL),
    ('11111111-1111-4111-8111-111111111103', NULL, 'Dominadas pronas', 'Espalda', 'Tracción vertical con peso corporal para dorsal ancho.', 'pull_ups', NULL),
    ('11111111-1111-4111-8111-111111111104', NULL, 'Remo con barra', 'Espalda', 'Tracción horizontal para densidad de espalda.', 'barbell_row', NULL),
    ('11111111-1111-4111-8111-111111111105', NULL, 'Sentadilla trasera con barra', 'Piernas', 'Básico de tren inferior con énfasis en cuádriceps.', 'back_squat', NULL),
    ('11111111-1111-4111-8111-111111111106', NULL, 'Peso muerto rumano', 'Femoral', 'Bisagra de cadera enfocada en isquiotibiales y glúteo.', 'romanian_deadlift', NULL),
    ('11111111-1111-4111-8111-111111111107', NULL, 'Press militar de pie', 'Hombros', 'Empuje vertical con barra para deltoides anterior y lateral.', 'overhead_press', NULL),
    ('11111111-1111-4111-8111-111111111108', NULL, 'Elevaciones laterales con mancuernas', 'Hombros', 'Aislamiento para cabeza lateral del deltoides.', 'lateral_raises', NULL),
    ('11111111-1111-4111-8111-111111111109', NULL, 'Curl de bíceps con barra', 'Bíceps', 'Flexión de codo para desarrollo de bíceps.', 'barbell_curl', NULL),
    ('11111111-1111-4111-8111-111111111110', NULL, 'Extensión de tríceps en polea', 'Tríceps', 'Extensión de codo en cable para tríceps.', 'tricep_pushdown', NULL)
ON CONFLICT (id) DO NOTHING;

-- 2. Usuario demo
INSERT INTO users (id, email, password_hash, name, weight_kg, height_cm)
VALUES (
           '22222222-2222-4222-8222-222222222201',
           'demo@gymtrack.local',
           '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5s6N8f6k8x6hQ9m1s2t3u4v5w6x7y',
           'Usuario Demo',
           82.00,
           180.00
       )
ON CONFLICT (id) DO NOTHING;

-- 3. Ejercicio propio del usuario demo
INSERT INTO exercises (id, user_id, name, muscle_group, description, media_key, deleted_at)
VALUES (
           '11111111-1111-4111-8111-111111111199',
           '22222222-2222-4222-8222-222222222201',
           'Remo Pendlay en barra',
           'Espalda',
           'Variante estricta desde el suelo para potencia y espalda.',
           'pendlay_row',
           NULL
       )
ON CONFLICT (id) DO NOTHING;

-- 4. Rutina del usuario demo
INSERT INTO routines (id, user_id, name, description, deleted_at)
VALUES (
           '33333333-3333-4333-8333-333333333301',
           '22222222-2222-4222-8222-222222222201',
           'Full Body Base',
           'Rutina inicial con básicos y un ejercicio propio.',
           NULL
       )
ON CONFLICT (id) DO NOTHING;

-- 5. Ejercicios de la rutina (ordenados con order_index)
INSERT INTO routine_exercises (routine_id, exercise_id, order_index)
VALUES
    ('33333333-3333-4333-8333-333333333301', '11111111-1111-4111-8111-111111111101', 0),
    ('33333333-3333-4333-8333-333333333301', '11111111-1111-4111-8111-111111111105', 1),
    ('33333333-3333-4333-8333-333333333301', '11111111-1111-4111-8111-111111111199', 2)
ON CONFLICT (routine_id, exercise_id) DO NOTHING;

-- 6. Sesión de entrenamiento completada (activa)
INSERT INTO workout_sessions (id, user_id, routine_id, started_at, finished_at, notes, deleted_at)
VALUES (
           '55555555-5555-4555-8555-555555555501',
           '22222222-2222-4222-8222-222222222201',
           '33333333-3333-4333-8333-333333333301',
           NOW() - INTERVAL '1 day',
           NOW() - INTERVAL '1 day' + INTERVAL '1 hour',
           'Sesión inicial de prueba',
           NULL
       )
ON CONFLICT (id) DO NOTHING;

-- 7. Series realizadas dentro de la sesión
INSERT INTO performed_sets (id, session_id, exercise_id, set_number, weight_kg, reps, is_completed, deleted_at)
VALUES
    ('66666666-6666-4666-8666-666666666601', '55555555-5555-4555-8555-555555555501', '11111111-1111-4111-8111-111111111101', 1, 60.00, 10, TRUE, NULL),
    ('66666666-6666-4666-8666-666666666602', '55555555-5555-4555-8555-555555555501', '11111111-1111-4111-8111-111111111101', 2, 70.00, 8, TRUE, NULL),
    ('66666666-6666-4666-8666-666666666603', '55555555-5555-4555-8555-555555555501', '11111111-1111-4111-8111-111111111105', 1, 80.00, 8, TRUE, NULL),
    ('66666666-6666-4666-8666-666666666604', '55555555-5555-4555-8555-555555555501', '11111111-1111-4111-8111-111111111199', 1, 55.00, 10, FALSE, NULL)
ON CONFLICT (id) DO NOTHING;