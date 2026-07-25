-- =============================================================================
-- V15 — Per-school academic calendar: term periods (start/end dates) and
-- holidays/breaks. SUPERADMIN-managed, purely informational (not wired into
-- the fee schedule's own "term" matching key, which stays a free-text field).
-- =============================================================================
CREATE TABLE academic_terms (
    id             BIGSERIAL PRIMARY KEY,
    school_id      BIGINT NOT NULL,
    deleted        BOOLEAN NOT NULL DEFAULT false,
    name           VARCHAR(100) NOT NULL,
    academic_year  VARCHAR(20),
    start_date     DATE NOT NULL,
    end_date       DATE NOT NULL
);

ALTER TABLE academic_terms ADD CONSTRAINT fk_academic_terms_school
    FOREIGN KEY (school_id) REFERENCES schools(id);

CREATE INDEX idx_academic_terms_school ON academic_terms (school_id) WHERE deleted = false;

CREATE TABLE holidays (
    id             BIGSERIAL PRIMARY KEY,
    school_id      BIGINT NOT NULL,
    deleted        BOOLEAN NOT NULL DEFAULT false,
    name           VARCHAR(255) NOT NULL,
    start_date     DATE NOT NULL,
    end_date       DATE NOT NULL,
    academic_year  VARCHAR(20)
);

ALTER TABLE holidays ADD CONSTRAINT fk_holidays_school
    FOREIGN KEY (school_id) REFERENCES schools(id);

CREATE INDEX idx_holidays_school ON holidays (school_id) WHERE deleted = false;
