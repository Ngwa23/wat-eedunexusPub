-- =============================================================================
-- V17 — SUPERADMIN-editable site logo (replaces the "EN" text mark in the
-- nav/sidebar across the public site, login page and dashboard).
-- =============================================================================
ALTER TABLE landing_content ADD COLUMN logo_base64 text;
