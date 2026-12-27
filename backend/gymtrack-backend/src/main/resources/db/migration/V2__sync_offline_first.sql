-- ============================================================================
-- V2__sync_offline_first.sql
-- Columnas necesarias para la sincronización offline-first
-- ============================================================================

-- Borrado lógico de sesiones: los demás dispositivos deben enterarse de que se borró
ALTER TABLE workout_sessions ADD COLUMN deleted_at TIMESTAMPTZ;

-- Las series no tenían ni fecha de modificación ni de borrado
ALTER TABLE performed_sets ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
ALTER TABLE performed_sets ADD COLUMN deleted_at TIMESTAMPTZ;

CREATE INDEX idx_performed_sets_session_updated ON performed_sets(session_id, updated_at);
