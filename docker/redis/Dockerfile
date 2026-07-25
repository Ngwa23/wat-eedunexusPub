# syntax=docker/dockerfile:1
# =============================================================================
# WAT-EEduNexus — Redis 7 image (cache retention layer)
#
# Bakes in the non-secret cache configuration (AOF + RDB persistence, LRU
# eviction, 30-min-TTL-friendly). The password is injected at run time from
# $REDIS_PASSWORD via entrypoint.sh so no secret lives in the image.
#
# Build:  docker build -t wat-eedunexus-redis:7 docker/redis
# (Normally built via docker-compose — see docker-compose.yml.)
# =============================================================================
FROM redis:7-alpine

COPY redis.conf /usr/local/etc/redis/redis.conf
COPY entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

EXPOSE 6379

# The upstream entrypoint drops privileges to the "redis" user; we replace only
# the command layer to load our config + password.
ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
