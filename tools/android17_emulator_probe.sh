#!/usr/bin/env bash
set -euo pipefail
mkdir -p out/android17
serial=$(adb devices | awk '$1 ~ /^emulator-[0-9]+$/ && $2 == "device" {print $1}')
[[ "$serial" =~ ^emulator-[0-9]+$ ]]
a() { adb -s "$serial" "$@"; }
prop() { a shell getprop "$1" | tr -d '\r'; }
[[ "$(prop ro.kernel.qemu)" == 1 ]]
[[ "$(prop sys.boot_completed)" == 1 ]]
[[ "$(prop ro.build.version.release)" == 17 ]]
[[ "$(prop ro.build.version.sdk)" == 37 ]]
[[ "$(a shell id -u | tr -d '\r')" != 0 ]]
[[ "$(a shell getenforce | tr -d '\r')" == Enforcing ]]
{
  for key in ro.build.version.release ro.build.version.sdk ro.product.cpu.abilist ro.build.fingerprint; do
    printf '%s=%s\n' "$key" "$(prop "$key")"
  done
  a shell uname -m
  a shell getenforce
  a shell service list
  a shell pm list packages --apex-only
} | tee out/android17/platform.txt
for service in activity package window; do
  a shell service check "$service" | grep -F 'found'
done
printf '%s\n' 'Platform probe passed; ARM64 guest runtime and boot remain unverified.' | tee out/android17/status.txt
