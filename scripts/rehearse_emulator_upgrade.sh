#!/usr/bin/env bash
# Disposable emulator ONLY. Rehearse an in-place APK upgrade using one runner's debug key.
set -euo pipefail

APK="app/build/outputs/apk/debug/app-debug.apk"
TEST_APK="app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
RUNNER="com.edenpractical.inventory.test/androidx.test.runner.AndroidJUnitRunner"
CLASS="com.edenpractical.inventory.UpgradePreservationTest"

run_stage() {
  local stage="$1"
  local method="$2"
  local output
  output="$(adb shell am instrument -w -e class "$CLASS#$method" -e edenUpgradeStage "$stage" "$RUNNER")"
  printf '%s\n' "$output"
  if ! grep -Fq 'OK (1 test)' <<< "$output"; then
    echo "Upgrade rehearsal stage '$stage' did not pass exactly one instrumented test" >&2
    exit 1
  fi
}

echo "Building first debug APK and instrumentation runner"
gradle --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r "$APK"
adb install -r "$TEST_APK"
run_stage seed seedForUpgrade

echo "Building second APK with a higher versionCode; signer remains the same on this runner"
EDEN_INTERNAL_VERSION_CODE=2 gradle --no-daemon :app:assembleDebug
adb install -r "$APK"
if ! adb shell dumpsys package com.edenpractical.inventory | grep -Eq 'versionCode=2([^0-9]|$)'; then
  echo "New versionCode not installed" >&2
  exit 1
fi
run_stage verify verifyAfterUpgrade
echo "Emulator in-place upgrade and seeded inventory/shopping persistence PASSED"
