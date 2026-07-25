-- =============================================================================
-- V16 — Singleton row for SUPERADMIN-editable public marketing-site content
-- (the "Our Story" photo and the hero onboarding message). Not tenant-owned —
-- this belongs to the platform's own site, not any one school.
-- =============================================================================
CREATE TABLE landing_content (
    id                  bigint PRIMARY KEY,
    hero_badge_text     varchar(255),
    about_photo_base64  text,
    updated_at          timestamp(6) with time zone NOT NULL DEFAULT now()
);

INSERT INTO landing_content (id, hero_badge_text) VALUES (1, 'Now onboarding schools for 2025 / 2026');
