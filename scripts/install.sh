#!/usr/bin/env bash
# Build the debug APK, push it to the connected phone, launch it.
# Extra args go straight to Gradle (e.g. scripts/install.sh --rerun-tasks).
source "$(dirname "${BASH_SOURCE[0]}")/env.sh"
cd "$PROJECT_ROOT"

require_device

"$GRADLE_BIN" :app:assembleDebug "$@"
"$ADB_BIN" install -r "$APK_DEBUG"
"$ADB_BIN" shell am start -n "$ACTIVITY" | grep -v '^Warning' || true
echo "Installed and launched: $APP_ID"