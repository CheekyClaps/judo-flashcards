#!/usr/bin/env bash
# JVM unit tests, no device needed.
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"
"$GRADLE_BIN" :app:testDebugUnitTest "$@"