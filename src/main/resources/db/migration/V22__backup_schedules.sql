-- =============================================================================
-- V22 — Replaces the single global "every N hours" backup_schedule row with a
-- list of schedules: each one scoped to either "All Schools" (scope_school_id
-- NULL) or one specific school, set to either back up or restore, and
-- recurring by day-of-week/day-of-month + time-of-day rather than a flat
-- interval. Carries the old singleton's enabled/last_run_at forward as one
-- converted "All Schools, Backup, Daily at 02:00" row (the old model had no
-- day/time to map from, so 02:00 is a reasonable default) rather than
-- silently discarding whatever was already configured.
-- =============================================================================
CREATE TABLE backup_schedules (
    id               BIGSERIAL PRIMARY KEY,
    scope_school_id  BIGINT,
    action           VARCHAR(10) NOT NULL,
    frequency        VARCHAR(10) NOT NULL,
    hour             INTEGER NOT NULL DEFAULT 2,
    minute           INTEGER NOT NULL DEFAULT 0,
    day_of_week      INTEGER,
    day_of_month     INTEGER,
    enabled          BOOLEAN NOT NULL DEFAULT false,
    last_run_at      TIMESTAMPTZ
);

-- ON DELETE CASCADE: a school-scoped schedule stops making sense once that school is gone
-- (whether via the new hard-delete-a-school action or the existing recycle-bin purge) — this
-- keeps either from failing on a leftover FK reference.
ALTER TABLE backup_schedules ADD CONSTRAINT fk_backup_schedules_school
    FOREIGN KEY (scope_school_id) REFERENCES schools(id) ON DELETE CASCADE;

ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_action_check
    CHECK (action IN ('BACKUP', 'RESTORE'));
ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_frequency_check
    CHECK (frequency IN ('DAILY', 'WEEKLY', 'MONTHLY'));
ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_hour_check CHECK (hour BETWEEN 0 AND 23);
ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_minute_check CHECK (minute BETWEEN 0 AND 59);
ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_dow_check CHECK (day_of_week BETWEEN 1 AND 7);
ALTER TABLE backup_schedules ADD CONSTRAINT backup_schedules_dom_check CHECK (day_of_month BETWEEN 1 AND 28);

INSERT INTO backup_schedules (scope_school_id, action, frequency, hour, minute, enabled, last_run_at)
SELECT NULL, 'BACKUP', 'DAILY', 2, 0, enabled, last_run_at FROM backup_schedule WHERE id = 1;

DROP TABLE backup_schedule;
