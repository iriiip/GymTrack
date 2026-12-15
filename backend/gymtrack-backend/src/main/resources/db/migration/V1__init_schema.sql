-- ============================================================================
-- V1__init_schema.sql
-- Esquema inicial GymTrack (Offline-First TFG) - PostgreSQL 18
-- ============================================================================

-- 1. USUARIOS (Identidad, Login y Perfil)
CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       name VARCHAR(120) NOT NULL,
                       weight_kg NUMERIC(5, 2),
                       height_cm NUMERIC(5, 2),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. EJERCICIOS (Catálogo oficial user_id = NULL + Ejercicios propios del usuario)
CREATE TABLE exercises (
                           id UUID PRIMARY KEY,
                           user_id UUID REFERENCES users(id) ON DELETE CASCADE,
                           name VARCHAR(150) NOT NULL,
                           muscle_group VARCHAR(60) NOT NULL,
                           description TEXT,
                           media_key VARCHAR(100),
                           created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                           deleted_at TIMESTAMPTZ
);

-- 3. RUTINAS (Plantillas de entrenamiento del usuario)
CREATE TABLE routines (
                          id UUID PRIMARY KEY,
                          user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                          name VARCHAR(150) NOT NULL,
                          description TEXT,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                          deleted_at TIMESTAMPTZ
);

-- 4. RUTINA <-> EJERCICIOS (Relación N:M 'includes' con orden)
CREATE TABLE routine_exercises (
                                   routine_id UUID NOT NULL REFERENCES routines(id) ON DELETE CASCADE,
                                   exercise_id UUID NOT NULL REFERENCES exercises(id) ON DELETE RESTRICT,
                                   order_index INTEGER NOT NULL CHECK (order_index >= 0),
                                   PRIMARY KEY (routine_id, exercise_id)
);

-- 5. SESIONES DE ENTRENAMIENTO (Registro real ejecutado)
CREATE TABLE workout_sessions (
                                  id UUID PRIMARY KEY,
                                  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                  routine_id UUID REFERENCES routines(id) ON DELETE SET NULL,
                                  started_at TIMESTAMPTZ NOT NULL,
                                  finished_at TIMESTAMPTZ,
                                  notes TEXT,
                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. SERIES REALIZADAS (Registros atómicos dentro de cada sesión)
CREATE TABLE performed_sets (
                                id UUID PRIMARY KEY,
                                session_id UUID NOT NULL REFERENCES workout_sessions(id) ON DELETE CASCADE,
                                exercise_id UUID NOT NULL REFERENCES exercises(id) ON DELETE RESTRICT,
                                set_number INTEGER NOT NULL CHECK (set_number >= 1),
                                weight_kg NUMERIC(6, 2) NOT NULL DEFAULT 0 CHECK (weight_kg >= 0),
                                reps INTEGER NOT NULL DEFAULT 0 CHECK (reps >= 0),
                                is_completed BOOLEAN NOT NULL DEFAULT FALSE
);

-- ============================================================================
-- ÍNDICES PARA RENDIMIENTO DE SINCRONIZACIÓN E HISTORIAL (HINTS)
-- ============================================================================
CREATE INDEX idx_exercises_user_updated ON exercises(user_id, updated_at);
CREATE INDEX idx_routines_user_updated ON routines(user_id, updated_at);
CREATE INDEX idx_sessions_user_updated ON workout_sessions(user_id, updated_at);
CREATE INDEX idx_sessions_user_finished ON workout_sessions(user_id, finished_at DESC);
CREATE INDEX idx_performed_sets_session ON performed_sets(session_id);
CREATE INDEX idx_performed_sets_exercise ON performed_sets(exercise_id);