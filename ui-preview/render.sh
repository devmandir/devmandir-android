#!/bin/sh
# Renders the Dev Mandir UI to PNGs (desktop Compose, headless).
# The project folder is a network mount, so the build runs from a copy in /tmp.
#   sh ui-preview/render.sh            -> /mnt/project-files/devmandir-android/screenshots/*.png
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
B="${B:-/tmp/ui-preview-build-$(basename "$ROOT")}"
DATA="${PANCHANG_DIR:-/mnt/project-files/kundli-engine/app_data/assets/panchang}"
OUT="${OUT:-$ROOT/screenshots}"
mkdir -p "$B/app/src/main/kotlin/com/devmandir/app" "$B/panchang-data/src/main" "$OUT"
rm -rf "$B/app/src/main/kotlin/com/devmandir/app/ui" "$B/panchang-data/src/main/kotlin" "$B/ui-preview/src" "$B/ui-preview/fonts"
cp -r "$ROOT/app/src/main/kotlin/com/devmandir/app/ui" "$B/app/src/main/kotlin/com/devmandir/app/ui"
cp -r "$ROOT/panchang-data/src/main/kotlin" "$B/panchang-data/src/main/kotlin"
mkdir -p "$B/ui-preview"
cp -r "$ROOT/ui-preview/src" "$ROOT/ui-preview/fonts" "$ROOT/ui-preview/build.gradle.kts" "$ROOT/ui-preview/settings.gradle.kts" "$B/ui-preview/"
cd "$B/ui-preview"
gradle --no-daemon -q render -Pfonts="$B/ui-preview/fonts" -Pdata="$DATA" -Pout="$OUT" -Pimages="$ROOT/app/src/main/assets/ui" "$@"
