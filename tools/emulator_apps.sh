#!/usr/bin/env bash
set -euo pipefail
mkdir -p out/emulator
serial=$(adb devices | awk '$1 ~ /^emulator-[0-9]+$/ && $2 == "device" {print $1}')
[[ "$serial" =~ ^emulator-[0-9]+$ ]]
a() { adb -s "$serial" "$@"; }
trap 'a logcat -d > out/emulator/logcat.txt || true' EXIT
a shell getprop > out/emulator/properties.txt
a install -r app/build/outputs/apk/debug/app-debug.apk
a install -r nightui/ui/build/outputs/apk/debug/ui-debug.apk
a install -r nightui/cc/build/outputs/apk/debug/cc-debug.apk
a logcat -c
for pkg in org.nightx.launcher org.nightx.ui org.nightx.cc; do
  component=$(a shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER "$pkg" | tr -d '\r' | tail -1)
  [[ "$component" == "$pkg/"* ]]
  for attempt in 1 2 3; do
    a shell am start -S -W -n "$component" | tee "out/emulator/$pkg-$attempt.txt"
    grep -q 'Status: ok' "out/emulator/$pkg-$attempt.txt"
    sleep 3
    a shell pidof "$pkg"
    a shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' | grep -F "$pkg"
  done
done
a logcat -d -s AndroidRuntime:E > out/emulator/crashes.txt
if grep -E 'Process: org\.nightx\.(launcher|ui|cc),' out/emulator/crashes.txt; then exit 1; fi
