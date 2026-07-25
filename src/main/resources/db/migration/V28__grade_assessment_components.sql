-- =============================================================================
-- V28 — Per-assessment-component marks on the gradebook.
--
-- A Subject's assessmentMethod (see V25) describes how it's graded, e.g.
-- "Oral / Written / Practical / Attitude". Previously a Grade row only held
-- one combined score. These four nullable columns let each component be
-- entered and marked separately, then shown broken out on the report card
-- (see report-card.html) alongside the Total (the existing `score` column,
-- still entered directly rather than auto-summed).
-- =============================================================================
ALTER TABLE grades ADD COLUMN oral_score DOUBLE PRECISION;
ALTER TABLE grades ADD COLUMN written_score DOUBLE PRECISION;
ALTER TABLE grades ADD COLUMN practical_score DOUBLE PRECISION;
ALTER TABLE grades ADD COLUMN attitude_score DOUBLE PRECISION;
