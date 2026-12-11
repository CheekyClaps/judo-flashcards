#!/usr/bin/env bash
# Publish the current release APK as a GitHub prerelease (a "beta").
#
# The app's update check (UpdateChecker) reads the newest release tag, so the
# tag must be exactly "v<versionName>" from app/build.gradle.kts. Bump the
# version there before running this; an existing tag makes gh fail loudly.
#
# Usage: scripts/release.sh
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/env.sh

"$GRADLE_BIN" :app:assembleRelease

VER=$(grep -o 'versionName = "[^"]*"' app/build.gradle.kts | cut -d'"' -f2)
SRC=app/build/outputs/apk/release/app-release.apk
ASSET="app/build/outputs/judo-cards-$VER-release.apk"
cp "$SRC" "$ASSET"

gh release create "v$VER" "$ASSET" \
    --prerelease \
    --title "Beta $VER" \
    --notes "Beta build $VER (release variant, signed with the dedicated beta
key). This key differs from the alpha debug builds, so uninstall the alpha
first — that wipes progress. The system installer asks once for 'install
unknown apps' if it has not been granted yet."

echo "released v$VER: $ASSET"