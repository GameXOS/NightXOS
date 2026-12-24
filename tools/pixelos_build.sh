#!/usr/bin/env bash
set -eo pipefail
# Run on a dedicated Android build host, never on a phone.
: "${PIXEL_WORKSPACE:?Set dedicated source workspace}"
: "${PIXEL_DEVICE:?Set verified PixelOS device codename}"
[[ "$PIXEL_DEVICE" =~ ^[a-zA-Z0-9_]+$ ]]
command -v repo >/dev/null
mkdir -p "$PIXEL_WORKSPACE"
cd "$PIXEL_WORKSPACE"
repo init -u https://github.com/PixelOS-AOSP/android_manifest.git -b 9a1763be2da6f2763fefac2f0d6e9d381bedbcb8 --git-lfs
repo sync -c -j "${SYNC_JOBS:-4}"
repo manifest -r -o nightx-source-lock.xml
source build/envsetup.sh
breakfast "$PIXEL_DEVICE"
m pixelos
test -n "$ANDROID_PRODUCT_OUT"
test -s "$ANDROID_PRODUCT_OUT/system.img"
sha256sum "$ANDROID_PRODUCT_OUT/system.img"
