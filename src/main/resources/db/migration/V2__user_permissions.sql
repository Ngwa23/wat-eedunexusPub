-- =============================================================================
-- V2 — Per-user granted capabilities
--
-- Adds a nullable CSV column holding capability flags (CREATE, EDIT, DELETE,
-- REPRODUCE) that a SUPERADMIN can grant a user on top of their role. Surfaced
-- as PERM_* authorities at authentication time.
-- =============================================================================
ALTER TABLE users ADD COLUMN permissions varchar(255);
