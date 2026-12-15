#!/bin/bash
# Installs the debug APK and runs Maestro flows. Output in $3: report.xml, screenshots (*.png),
# maestro logs and logcat. Exit code = Maestro's (non-zero if any flow failed).
set -u
APK=${1:-app/build/outputs/apk/debug/app-debug.apk}
PART=${2:-.maestro}
OUT=${3:-e2e}
mkdir -p "$OUT/shots"
# PART: a flows folder (".maestro/home"), an area ("home"), or one part of an area ("home-1-2" =
# the 1st of 2 parts: flows 1, 3, 5... in name order). A part is copied to .maestro/_part, next to
# .maestro/common, so the flows' "../common/..." paths still work.
if [ -d "$PART" ]; then FLOWS=$PART
elif [[ "$PART" =~ ^([a-z_]+)-([0-9]+)-([0-9]+)$ ]]; then
  AREA=${BASH_REMATCH[1]}; K=${BASH_REMATCH[2]}; N=${BASH_REMATCH[3]}
  mkdir -p .maestro/_part
  i=0
  for f in $(ls .maestro/"$AREA"/*.yaml | sort); do
    [ $((i % N + 1)) -eq "$K" ] && cp "$f" .maestro/_part/
    i=$((i+1))
  done
  echo "part $K of $N in $AREA: $(ls .maestro/_part | tr '\n' ' ')"
  FLOWS=.maestro/_part
else FLOWS=.maestro/$PART
fi
adb wait-for-device
adb shell settings put global window_animation_scale 0 || true
# A cold-booted emulator is slow for a while and shows "Pixel Launcher isn't responding" over the app.
# Hide system error dialogs, let the system settle, then close anything left open.
adb shell settings put global hide_error_dialogs 1 || true
for i in $(seq 1 30); do [ "$(adb shell getprop init.svc.bootanim | tr -d '\r')" = "stopped" ] && break; sleep 2; done
sleep 25
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1 || true
adb shell input keyevent KEYCODE_HOME || true
adb install -r "$APK"
# Compile the app ahead of time, as a phone does for a Play Store app (baseline profile + background
# compile). Fresh-installed code on the emulator runs interpreted and its first frame can take 10+ s,
# long enough for Android to close the app as "not responding".
timeout 300 adb shell cmd package compile -m speed -f com.devmandir.app || true
# warm-up: open the app once so the launcher's first-start work is over before the first flow
# keep opening it until it stays in front for 20 s (a fresh emulator's launcher can take the screen back for a while)
for i in $(seq 1 6); do
  adb shell monkey -p com.devmandir.app -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
  sleep 20
  if adb shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp" | grep -q com.devmandir.app; then echo "warm-up ok after $i"; break; fi
  echo "warm-up: launcher in front, retry $i"
done
adb shell am force-stop com.devmandir.app || true
# Second warm-up from cleared data, the way every flow starts (clearState). The first clean start
# on a fresh emulator draws its first frame for 6-8 s (software GPU), and with error dialogs hidden
# Android then closes the app as "not responding". Take that hit here, not in the first flow.
for i in 1 2; do
  adb shell pm clear com.devmandir.app >/dev/null 2>&1 || true
  adb shell am start -n com.devmandir.app/.android.MainActivity --es dm_city delhi --es dm_screen home >/dev/null 2>&1 || true
  sleep 25
  adb shell am force-stop com.devmandir.app || true
done
adb shell input keyevent KEYCODE_HOME || true
adb logcat -G 16M || true
adb logcat -c
ROOT=$(pwd)
# takeScreenshot writes into the current folder, so run from the output folder.
# stop Maestro after 48 min so the results below are still packed and uploaded
( cd "$OUT/shots" && timeout 48m maestro test "$ROOT/$FLOWS" --format junit --output "$ROOT/$OUT/report.xml" ) 2>&1 | tee "$OUT/maestro.log"
rc=${PIPESTATUS[0]}
adb logcat -d > "$OUT/logcat.txt"
# Flow names in the debug folder can hold characters that artifact upload refuses (">", ":"), so pack it.
# Failure screenshots from it are also copied into shots/ with plain names.
tar -czf "$OUT/maestro-debug.tgz" -C ~/.maestro tests 2>/dev/null || true
n=0; find ~/.maestro/tests -name "*.png" 2>/dev/null | while read -r f; do n=$((n+1)); cp "$f" "$OUT/shots/debug_$(basename "$(dirname "$f")" | tr -c 'A-Za-z0-9_-' '_' | cut -c1-60)_$n.png"; done
grep -A 30 "FATAL EXCEPTION" "$OUT/logcat.txt" | head -80 || true
exit $rc
