-- =============================================================================
-- V14 — Per-school fee schedule lines (Registration, Term 1/2/3, and any other
-- fee a school needs), replacing the old hardcoded, single-shared FeeSchedule
-- Java config. SUPERADMIN-managed; auto-seeded with starter defaults when a
-- school is created (see FeeScheduleSeedService).
-- =============================================================================
CREATE TABLE fee_schedule_lines (
    id             BIGSERIAL PRIMARY KEY,
    school_id      BIGINT NOT NULL,
    deleted        BOOLEAN NOT NULL DEFAULT false,
    label          VARCHAR(255) NOT NULL,
    term           VARCHAR(100) NOT NULL,
    category       VARCHAR(20) NOT NULL DEFAULT 'OTHER',
    amount         DOUBLE PRECISION NOT NULL DEFAULT 0,
    academic_year  VARCHAR(20),
    sort_order     INTEGER NOT NULL DEFAULT 0
);

ALTER TABLE fee_schedule_lines ADD CONSTRAINT fk_fee_schedule_lines_school
    FOREIGN KEY (school_id) REFERENCES schools(id);

ALTER TABLE fee_schedule_lines ADD CONSTRAINT fee_schedule_lines_category_check
    CHECK (category IN ('REGISTRATION', 'TUITION', 'OTHER'));

CREATE INDEX idx_fee_schedule_lines_school ON fee_schedule_lines (school_id) WHERE deleted = false;

-- Backfill: every school that already existed before this feature shipped gets the same
-- starter schedule a brand-new school gets via FeeScheduleSeedService, so no existing school
-- is left with an empty fee schedule after this migration runs.
INSERT INTO fee_schedule_lines (school_id, label, term, category, amount, academic_year, sort_order)
SELECT s.id, v.label, v.term, v.category, v.amount, '2025/2026', v.sort_order
FROM schools s
CROSS JOIN (VALUES
    ('Registration Fee', 'Registration', 'REGISTRATION', 300.0, 0),
    ('Term 1 Tuition',   'Term 1',       'TUITION',      1200.0, 1),
    ('Term 2 Tuition',   'Term 2',       'TUITION',      800.0, 2),
    ('Term 3 Tuition',   'Term 3',       'TUITION',      500.0, 3)
) AS v(label, term, category, amount, sort_order);
