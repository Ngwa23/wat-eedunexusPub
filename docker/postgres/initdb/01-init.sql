-- WAT-EEduNexus — PostgreSQL first-boot initialisation.
--
-- Runs ONCE, only when the data directory is empty (Postgres official-image
-- convention). The database and the "wateedunexus" role are already created by
-- the entrypoint from POSTGRES_DB / POSTGRES_USER before this script runs, so
-- here we only apply database-level settings and extensions.
--
-- Schema/tables are NOT created here: the app owns the schema via Hibernate
-- (spring.jpa.hibernate.ddl-auto=update) and builds it on first start.

-- Connect to the application database (matches POSTGRES_DB=wateedunexus).
\connect wateedunexus

-- Case-insensitive text (handy for email/username uniqueness) and UUIDs, in
-- case the domain model starts using them. No-ops if unused.
CREATE EXTENSION IF NOT EXISTS citext;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Keep timestamps consistent regardless of the host's locale.
ALTER DATABASE wateedunexus SET timezone TO 'UTC';
