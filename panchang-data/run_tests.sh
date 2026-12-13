#!/bin/sh
# Builds and tests panchang-data outside the shared folder (Gradle writes .gradle/ and build/ next to
# the sources, and the project folder is a network mount).
#   sh run_tests.sh                 # all tests
#   PANCHANG_DIR=/other/assets/panchang sh run_tests.sh
#   sh run_tests.sh --tests '*TimeFmt*'
set -e
SRC=$(cd "$(dirname "$0")" && pwd)
BUILD=${BUILD:-/tmp/panchang-data-build}
mkdir -p "$BUILD"
rm -rf "$BUILD/src"
cp -r "$SRC/settings.gradle.kts" "$SRC/build.gradle.kts" "$SRC/src" "$BUILD/"
cd "$BUILD"
gradle --no-daemon -q --max-workers=2 test "$@"
echo "panchang-data: tests passed (reports: $BUILD/build/reports/tests/test/index.html)"
