#!/bin/sh
# WAT-EEduNexus — Redis entrypoint.
# Starts redis-server with the baked-in config and injects the password from the
# environment (kept out of the image). Any extra args are passed through.
set -eu

CONF=/usr/local/etc/redis/redis.conf

if [ -n "${REDIS_PASSWORD:-}" ]; then
  set -- "$CONF" --requirepass "$REDIS_PASSWORD" "$@"
else
  # No password provided (local/dev). Redis will accept unauthenticated
  # connections — do not run this way in production.
  echo "WARNING: REDIS_PASSWORD is empty; starting Redis without authentication." >&2
  set -- "$CONF" "$@"
fi

# Hand off to the upstream entrypoint: when started as root it fixes /data
# ownership and drops privileges to the "redis" user (via gosu) before exec'ing
# redis-server. Running as that user is what lets AOF/RDB write to the volume.
exec docker-entrypoint.sh redis-server "$@"
