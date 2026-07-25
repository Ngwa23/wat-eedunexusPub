-- =============================================================================
-- V21 — School scope on stored_backups, so a backup can be either whole-database
-- (school_id NULL) or a single school's data. Deliberately not a real FK: a
-- backup should stay listed/downloadable even after the school it came from
-- is later renamed or deleted, so this is a denormalized snapshot, not a live
-- reference.
-- =============================================================================
ALTER TABLE stored_backups ADD COLUMN school_id BIGINT;
ALTER TABLE stored_backups ADD COLUMN school_name VARCHAR(255);
ALTER TABLE stored_backups ADD COLUMN school_code VARCHAR(50);
