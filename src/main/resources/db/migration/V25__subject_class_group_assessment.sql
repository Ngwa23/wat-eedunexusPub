-- =============================================================================
-- V25 — Per-class-group subjects with an assessment method.
--
-- Subjects previously applied uniformly across a whole school (see V1's
-- subjects table). Some schools run a competency-based curriculum where the
-- subject list itself differs by class-group (e.g. ICT only from Level 2
-- up) and each subject specifies how it's assessed (Oral / Written /
-- Practical / Attitude, etc). class_group mirrors fee_schedule_lines'
-- column from V24: NULL applies school-wide, preserving today's behaviour
-- for every existing subject/school.
-- =============================================================================
ALTER TABLE subjects ADD COLUMN class_group VARCHAR(100);
ALTER TABLE subjects ADD COLUMN assessment_method VARCHAR(255);

CREATE INDEX idx_subjects_class_group ON subjects (school_id, class_group) WHERE deleted = false;
