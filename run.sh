#!/usr/bin/env bash
#
# run.sh — Build and launch the FPS game.
#
# Builds the fat JAR via Gradle Shadow plugin, then runs it.
# Usage: ./run.sh
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "=== Building fat JAR ==="
./gradlew shadowJar --warning-mode=summary

# Find the shadow JAR (the one with -all classifier)
JAR=$(find build/libs -name '*-all.jar' -type f | head -n 1)

if [ -z "$JAR" ]; then
    echo "ERROR: Shadow JAR not found in build/libs/" >&2
    exit 1
fi

echo "=== Launching $JAR ==="
exec java -jar "$JAR" "$@"
