#!/usr/bin/env bash
#
# verify.sh — Run all tests and verify the build.
#
# Runs the full test suite (./gradlew check) and builds the fat JAR
# (./gradlew shadowJar) to confirm everything compiles and passes.
#
# Usage: ./verify.sh
#
# Exit code 0 = all good, non-zero = something failed.
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

PASS=true

echo ""
echo "========================================"
echo "  VERIFICATION: Running all tests"
echo "========================================"
echo ""

if ./gradlew check --warning-mode=summary; then
    echo ""
    echo "  [PASS] All tests passed."
else
    echo ""
    echo "  [FAIL] Tests failed." >&2
    PASS=false
fi

echo ""
echo "========================================"
echo "  VERIFICATION: Building fat JAR"
echo "========================================"
echo ""

if ./gradlew shadowJar --warning-mode=summary; then
    JAR=$(find build/libs -name '*-all.jar' -type f | head -n 1)
    if [ -n "$JAR" ]; then
        echo ""
        echo "  [PASS] Fat JAR built: $JAR"
    else
        echo ""
        echo "  [FAIL] shadowJar task succeeded but JAR not found in build/libs/" >&2
        PASS=false
    fi
else
    echo ""
    echo "  [FAIL] Fat JAR build failed." >&2
    PASS=false
fi

echo ""
echo "========================================"
if [ "$PASS" = true ]; then
    echo "  RESULT: ALL CHECKS PASSED"
    echo "========================================"
    echo ""
    exit 0
else
    echo "  RESULT: VERIFICATION FAILED"
    echo "========================================"
    echo ""
    exit 1
fi
