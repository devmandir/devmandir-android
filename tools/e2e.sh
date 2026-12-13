#!/bin/bash
# Installs the debug APK and runs Maestro flows. Output in $3: report.xml, screenshots (*.png),
# maestro logs and logcat. Exit code = Maestro's (non-zero if any flow failed).
set -u
APK=${1:-app/build/outputs/apk/debug/app-debug.apk}
FLOWS=${2:-.maestro}
OUT=${3:-e2e}
mkdir -p "$OUT/shots"
adb wait-for-device
adb shell settings put global window_animation_scale 0 || true
adb install -r "$APK"
adb logcat -c
ROOT=$(pwd)
# takeScreenshot writes into the current folder, so run from the output folder.
( cd "$OUT/shots" && maestro test "$ROOT/$FLOWS" --format junit --output "$ROOT/$OUT/report.xml" ) 2>&1 | tee "$OUT/maestro.log"
rc=${PIPESTATUS[0]}
adb logcat -d > "$OUT/logcat.txt"
cp -r ~/.maestro/tests "$OUT/maestro-debug" 2>/dev/null || true
grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" | head -80 || true
exit $rc
