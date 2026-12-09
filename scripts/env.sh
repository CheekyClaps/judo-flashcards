#!/usr/bin/env bash
# Shared environment for every script in this folder. Source it, don't run it.

set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
export PROJECT_ROOT

# Android SDK location. Override with ANDROID_HOME if the SDK lives elsewhere.
if [[ -z "${ANDROID_HOME:-}" ]]; then
  if [[ -d "$HOME/Android/Sdk" ]]; then
    export ANDROID_HOME="$HOME/Android/Sdk"
  elif [[ -d "$HOME/Library/Android/sdk" ]]; then
    export ANDROID_HOME="$HOME/Library/Android/sdk"
  else
    echo "ANDROID_HOME is not set and no SDK found in the usual places." >&2
    exit 1
  fi
fi
export ANDROID_HOME

# Gradle: prefer the wrapper if it exists, otherwise fall back to a cached
# distribution (this machine has no gradle on PATH).
GRADLE_BIN=""
if [[ -x "$PROJECT_ROOT/gradlew" ]]; then
  GRADLE_BIN="$PROJECT_ROOT/gradlew"
else
  CACHED="$( { find "$HOME/.gradle/wrapper/dists" -maxdepth 5 -type f -path '*/bin/gradle' 2>/dev/null || true; } \
    | sort -V | tail -1)"
  if [[ -n "${CACHED:-}" ]]; then
    GRADLE_BIN="$CACHED"
  fi
fi
if [[ -z "$GRADLE_BIN" ]] && command -v gradle >/dev/null 2>&1; then
  GRADLE_BIN="$(command -v gradle)"
fi
if [[ -z "$GRADLE_BIN" ]]; then
  echo "No gradle found. Install Gradle 9.6+ or run once via the wrapper." >&2
  exit 1
fi
export GRADLE_BIN

APK_DEBUG="$PROJECT_ROOT/app/build/outputs/apk/debug/app-debug.apk"
export APK_DEBUG

APP_ID="dev.judocards.app"
ACTIVITY="$APP_ID/.MainActivity"
export APP_ID ACTIVITY

ADB_BIN="${ANDROID_HOME}/platform-tools/adb"
if [[ ! -x "$ADB_BIN" ]]; then
  ADB_BIN="$(command -v adb || true)"
fi
export ADB_BIN

require_device() {
  if [[ -z "${ADB_BIN:-}" ]]; then
    echo "adb not found (SDK platform-tools missing)." >&2
    return 1
  fi
  "$ADB_BIN" devices -l
  local sdk
  sdk="$("$ADB_BIN" shell getprop ro.build.version.sdk 2>/dev/null || true)"
  if [[ -z "$sdk" ]]; then
    cat >&2 <<'EOF'
No responsive device. Check:
  - USB debugging enabled on the phone
  - the "Allow USB debugging" prompt tapped (adb devices shows 'unauthorized' until then)
  - cable is data-capable, not charge-only
EOF
    return 1
  fi
  echo "Device SDK: $sdk"
  return 0
}