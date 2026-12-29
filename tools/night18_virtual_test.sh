#!/usr/bin/env bash
# Run only in a dedicated Cuttlefish virtual-device workspace.
set -euo pipefail
: "${NIGHT_CVD_DIR:?Dedicated Cuttlefish workspace required}"
: "${NIGHT_CVD_SERIAL:?Explicit virtual device serial required}"
cd "$NIGHT_CVD_DIR"
test -c /dev/kvm
test -x bin/launch_cvd
test -x bin/stop_cvd
test -x bin/adb
export HOME="$PWD"
adb="$PWD/bin/adb"
# Refuse a pre-existing device or ambiguous target.
"$adb" start-server
if "$adb" devices | awk 'NR>1 && NF>=2 {found=1} END {exit !found}'; then
  echo "Dedicated adb server must have no connected devices" >&2
  exit 1
fi
trap 'bin/stop_cvd || true' EXIT
bin/launch_cvd --daemon
timeout 600 "$adb" -s "$NIGHT_CVD_SERIAL" wait-for-device
for ((i=0;i<180;i++)); do
  boot=$("$adb" -s "$NIGHT_CVD_SERIAL" shell getprop sys.boot_completed | tr -d '\r')
  [[ "$boot" == 1 ]] && break
  sleep 5
done
[[ "$boot" == 1 ]]
[[ $("$adb" -s "$NIGHT_CVD_SERIAL" shell getprop ro.build.version.release | tr -d '\r') == 18 ]]
[[ $("$adb" -s "$NIGHT_CVD_SERIAL" shell getenforce | tr -d '\r') == Enforcing ]]
"$adb" -s "$NIGHT_CVD_SERIAL" shell pm path org.nightx.launcher | grep '^package:'
"$adb" -s "$NIGHT_CVD_SERIAL" shell getprop ro.build.fingerprint
"$adb" -s "$NIGHT_CVD_SERIAL" logcat -d -b crash > night18-crash.log
echo "Virtual Android 18 boot, SELinux and NightLauncher presence verified."
