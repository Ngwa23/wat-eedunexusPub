-- =============================================================================
-- V27 — Repeater flag on students, feeding the repeater count shown on
-- class-wide report cards (see ReportCardService#buildClass).
-- =============================================================================
ALTER TABLE students ADD COLUMN repeater BOOLEAN NOT NULL DEFAULT false;
