#!/usr/bin/env bash
# ------------------------------------------------------------
# WAT-EEduNexus — Victory Educational Center
# One-command launcher for macOS (Homebrew)
# ------------------------------------------------------------
set -e

# Load secrets from .env (git-ignored) so a native run gets the same
# JWT_SECRET and seed credentials as the Docker Compose path. Variables
# already set in the shell win, so `SEED_ADMIN_PASSWORD=... ./run.sh`
# still overrides the file.
if [ -f .env ]; then
  while IFS= read -r line || [ -n "$line" ]; do
    line="${line#"${line%%[![:space:]]*}"}"          # trim leading whitespace
    case "$line" in ''|'#'*) continue ;; esac
    key="${line%%=*}"
    val="${line#*=}"
    case "$key" in ''|*[!A-Za-z0-9_]*) continue ;; esac
    [ -n "${!key-}" ] && continue
    val="${val%\"}"; val="${val#\"}"
    val="${val%\'}"; val="${val#\'}"
    export "$key=$val"
  done < .env
fi

# Point at JDK 21 (installed via: brew install openjdk@21)
if [ -d "/usr/local/opt/openjdk@21" ]; then
  export JAVA_HOME="/usr/local/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
elif [ -d "/opt/homebrew/opt/openjdk@21" ]; then
  export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
fi
export PATH="$JAVA_HOME/bin:$PATH"

# Ensure PostgreSQL is running and the database exists
if command -v pg_isready >/dev/null 2>&1; then
  pg_isready >/dev/null 2>&1 || brew services start postgresql@16 || true
fi
createdb wateedunexus 2>/dev/null || true

# Ensure Redis is running (used for server-side cache retention).
# The app still runs if Redis is down — it just falls back to the database.
if command -v redis-cli >/dev/null 2>&1; then
  redis-cli ping >/dev/null 2>&1 || brew services start redis || true
else
  brew services start redis 2>/dev/null || true
fi

echo "Using JAVA_HOME=$JAVA_HOME"
java -version
echo "Starting WAT-EEduNexus on http://localhost:8080 ..."
exec mvn spring-boot:run
