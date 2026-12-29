#!/usr/bin/env bash
set -euo pipefail
: "${PIXEL_WORKSPACE:?}"
: "${NIGHT_APK:?}"
: "${NIGHT_APK_SHA256:?}"
root=$(cd "$(dirname "$0")/.." && pwd)
test -f "$PIXEL_WORKSPACE/build/envsetup.sh"
test -s "$NIGHT_APK"
[[ "$NIGHT_APK_SHA256" =~ ^[a-f0-9]{64}$ ]]
actual=$(sha256sum "$NIGHT_APK" | cut -d ' ' -f 1)
test "$actual" = "$NIGHT_APK_SHA256"
dest="$PIXEL_WORKSPACE/vendor/nightx"
test ! -e "$dest"
mkdir -p "$dest/prebuilts"
cp "$root/system/prebuilts/Android.bp" "$dest/prebuilts/"
cp "$NIGHT_APK" "$dest/prebuilts/NightLauncher.apk"
cp -r "$root/system/overlays" "$dest/"
cp "$root/system/night_apps.mk" "$dest/"
echo "Staged NightXOS modules. Device product must inherit vendor/nightx/night_apps.mk."
