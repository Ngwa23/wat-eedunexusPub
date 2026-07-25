-- =============================================================================
-- V3 — Soft delete
--
-- Adds a `deleted` flag to every data table. A delete now flips this to true
-- (via each entity's @SQLDelete) instead of removing the row; normal queries are
-- auto-filtered to deleted = false (@SQLRestriction). The SUPERADMIN recycle bin
-- (TrashController) reads and restores these rows via native SQL.
--
-- Existing rows default to false (i.e. active / not deleted).
-- =============================================================================
ALTER TABLE announcements  ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE appointments   ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE attendance     ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE expenses       ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE fee_invoices   ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE grades         ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE messages       ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE parents        ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE personnel      ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE school_classes ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE students       ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE subjects       ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE teachers       ADD COLUMN deleted boolean NOT NULL DEFAULT false;
ALTER TABLE users          ADD COLUMN deleted boolean NOT NULL DEFAULT false;

-- Partial indexes so the deleted=false filter (used by every read) stays fast.
CREATE INDEX idx_students_active   ON students   (id) WHERE deleted = false;
CREATE INDEX idx_grades_active     ON grades     (id) WHERE deleted = false;
CREATE INDEX idx_fee_invoices_active ON fee_invoices (id) WHERE deleted = false;
