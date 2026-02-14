#!/usr/bin/env bash
set -euo pipefail

# Use local Gradle cache to avoid permission issues with ~/.gradle
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-"$(pwd)/.gradle-local"}"

# Prefer Java 17 (project target); override if JAVA_HOME already set
if [[ -z "${JAVA_HOME:-}" ]]; then
  if command -v /usr/libexec/java_home >/dev/null 2>&1; then
    export JAVA_HOME=$(/usr/libexec/java_home -v 17 2>/dev/null || true)
  fi
fi

# Avoid daemon when sockets are restricted
exec gradle --no-daemon bootRun "$@"
