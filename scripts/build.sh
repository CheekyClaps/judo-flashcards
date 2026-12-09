#!/usr/bin/env bash
# Compile the debug APK. Extra args are passed straight to Gradle.
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"
echo "gradle: $GRADLE_BIN"
"$GRADLE_BIN" :app:assembleDebug "$@"