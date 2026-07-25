-- =============================================================================
-- V24 — Per-class-group fee schedules with installment due dates.
--
-- A school's fee schedule previously applied one flat set of lines to every
-- class (see V14). Some schools charge different amounts per class group and
-- bill in installments with fixed calendar deadlines rather than open-ended
-- terms, so each line can now optionally be scoped to a class_group (NULL =
-- applies school-wide, preserving today's behaviour for every existing
-- school) and carry its own due_date instead of relying on the generic
-- "+30 days from provisioning" fallback.
-- =============================================================================
ALTER TABLE fee_schedule_lines ADD COLUMN class_group VARCHAR(100);
ALTER TABLE fee_schedule_lines ADD COLUMN due_date DATE;

CREATE INDEX idx_fee_schedule_lines_class_group ON fee_schedule_lines (school_id, class_group) WHERE deleted = false;
