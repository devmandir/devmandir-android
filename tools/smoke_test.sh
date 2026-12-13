#!/bin/bash
# Emulator smoke test: installs the debug APK, opens each screen (debug-only intent extras),
# takes a screenshot, and fails if the app crashed. Output: smoke/*.png + smoke/logcat.txt
set -u
APK=${1:-app/build/outputs/apk/debug/app-debug.apk}
OUT=${2:-smoke}
PKG=com.devmandir.app
ACT=$PKG/.android.MainActivity
mkdir -p "$OUT"
adb wait-for-device
adb install -r -g "$APK"
adb logcat -c
fail=0
shot() {  # name screen theme
  adb shell am force-stop $PKG
  adb shell am start -W -n $ACT --es dm_city delhi --es dm_theme "$3" --es dm_screen "$2" >/dev/null
  sleep 6
  if ! adb shell pidof $PKG >/dev/null; then echo "CRASH on $1"; fail=1; fi
  adb exec-out screencap -p > "$OUT/$1.png"
  echo "shot $1"
}
for t in light dark; do
  for s in home panchang choghadiya hora lagna month festivals settings drawer chat; do
    shot "${s}_${t}" "$s" "$t"
  done
done
shot mandir_light mandir light
shot status_light status light
adb logcat -d > "$OUT/logcat.txt"
if grep -q "FATAL EXCEPTION" "$OUT/logcat.txt"; then
  echo "FATAL EXCEPTION in logcat:"; grep -A 25 "FATAL EXCEPTION" "$OUT/logcat.txt" | head -60; fail=1
fi
exit $fail
