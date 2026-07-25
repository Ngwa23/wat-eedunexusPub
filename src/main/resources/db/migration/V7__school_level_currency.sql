-- =============================================================================
-- V7 — School level (drives Cameroon-curriculum auto-seeding at creation) and
-- billing currency (XAF/FCFA default, USD/EUR selectable).
-- =============================================================================
ALTER TABLE schools ADD COLUMN school_level varchar(20) NOT NULL DEFAULT 'PRIMARY';
ALTER TABLE schools ADD CONSTRAINT schools_school_level_check
    CHECK (school_level IN ('PRE_NURSERY', 'NURSERY', 'PRIMARY', 'SECONDARY', 'UNIVERSITY'));

ALTER TABLE schools ADD COLUMN currency varchar(3) NOT NULL DEFAULT 'XAF';
ALTER TABLE schools ADD CONSTRAINT schools_currency_check
    CHECK (currency IN ('XAF', 'USD', 'EUR'));
