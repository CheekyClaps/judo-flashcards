#!/usr/bin/env bash
# Publish the current debug APK as a GitHub prerelease (an "alpha").
#
# The app's update check (UpdateChecker) reads the newest release tag, so the
# tag must be exactly "v<versionName>" from app/build.gradle.kts. Bump the
# version there before running this; an existing tag makes gh fail loudly.
#
# Usage: scripts/release.sh
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/env.sh

"$GRADLE_BIN" :app:assembleDebug

VER=$(grep -o 'versionName = "[^"]*"' app/build.gradle.kts | cut -d'"' -f2)
SRC=app/build/outputs/apk/debug/app-debug.apk
ASSET="app/build/outputs/judo-cards-$VER-debug.apk"
cp "$SRC" "$ASSET"

gh release create "v$VER" "$ASSET" \
    --prerelease \
    --title "Alpha $VER" \
    --notes "Alpha build $VER (debug-signed, same key as previous alphas).
Install over the previous alpha; the system installer asks once for
'install unknown apps' if it has not been granted yet."

echo "released v$VER: $ASSET"