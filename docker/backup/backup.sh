#!/bin/sh
# =============================================================================
# Automatic PostgreSQL backup loop for WAT-EEduNexus.
#
# Runs pg_dump against the `postgres` service on a schedule, writing timestamped,
# gzip-compressed dumps to /backups (a host-mounted directory), and rotates old
# dumps so only the newest BACKUP_KEEP are retained. A dump runs immediately on
# start, then every BACKUP_INTERVAL_HOURS.
#
# Restore a dump with:
#   gunzip -c backups/wateedunexus-YYYYmmdd-HHMMSS.sql.gz | \
#     docker compose exec -T postgres psql -U <user> -d <db>
# =============================================================================
set -eu

: "${POSTGRES_DB:?POSTGRES_DB is required}"
: "${POSTGRES_USER:?POSTGRES_USER is required}"
: "${PGPASSWORD:?PGPASSWORD is required}"
INTERVAL_HOURS="${BACKUP_INTERVAL_HOURS:-6}"
KEEP="${BACKUP_KEEP:-14}"
DIR=/backups

mkdir -p "$DIR"
echo "[backup] started — every ${INTERVAL_HOURS}h, keeping newest ${KEEP}, into ${DIR}"

while true; do
  ts=$(date +%Y%m%d-%H%M%S)
  part="$DIR/.wateedunexus-$ts.sql.gz.part"
  final="$DIR/wateedunexus-$ts.sql.gz"
  if pg_dump -h postgres -U "$POSTGRES_USER" "$POSTGRES_DB" | gzip -9 > "$part"; then
    mv "$part" "$final"
    echo "[backup] wrote $(basename "$final") ($(wc -c < "$final") bytes)"
  else
    echo "[backup] FAILED at $ts" >&2
    rm -f "$part"
  fi

  # Rotate: delete everything older than the newest $KEEP dumps.
  # shellcheck disable=SC2012
  ls -1t "$DIR"/wateedunexus-*.sql.gz 2>/dev/null | tail -n +"$((KEEP + 1))" | while read -r old; do
    rm -f "$old" && echo "[backup] rotated out $(basename "$old")"
  done

  sleep "$((INTERVAL_HOURS * 3600))"
done
