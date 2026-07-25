# syntax=docker/dockerfile:1
# =============================================================================
# WAT-EEduNexus — PostgreSQL 16 image
#
# Mirrors the database this app expects (see application.properties):
#   database : wateedunexus        (POSTGRES_DB)
#   role     : wateedunexus        (POSTGRES_USER)
#   auth     : scram-sha-256 over TCP
#
# The role/password/db name themselves come from the environment (.env) at run
# time so no secret is baked into the image. This Dockerfile bakes in the parts
# that are config, not secret: locale, timezone, scram auth, and a first-boot
# init script placed in /docker-entrypoint-initdb.d.
#
# Build:  docker build -t wat-eedunexus-postgres:16 docker/postgres
# (Normally built via docker-compose — see docker-compose.yml.)
# =============================================================================
FROM postgres:16-alpine

# UTF-8 database + a stable timezone for report-card / attendance timestamps.
ENV LANG=en_US.utf8 \
    TZ=UTC \
    PGTZ=UTC \
    POSTGRES_INITDB_ARGS="--auth-host=scram-sha-256 --encoding=UTF8"

# Enforce password auth (scram) for TCP connections from the app container.
ENV POSTGRES_HOST_AUTH_METHOD=scram-sha-256

# First-boot only (runs when the data directory is empty). Idempotent SQL that
# tunes the freshly-created "wateedunexus" database.
COPY initdb/ /docker-entrypoint-initdb.d/

EXPOSE 5432

# The upstream image already ships a HEALTHCHECK-friendly pg_isready and drops
# privileges from root to the "postgres" user via its entrypoint.
