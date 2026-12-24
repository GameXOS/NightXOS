#!/usr/bin/env bash
set -eo pipefail
# Run on a dedicated Android build host, never on a phone.
: "${PIXEL_WORKSPACE:?Set dedicated source workspace}"
: "${PIXEL_DEVICE:?Set verified PixelOS device codename}"
[[ "$PIXEL_DEVICE" =~ ^[a-zA-Z0-9_]+$ ]]
root=$(cd "$(dirname "$0")/.." && pwd)
: "${NIGHT_PRODUCT_MK:?Set verified device product makefile relative to source tree}"
: "${NIGHT_OUTPUT:?Set output directory}"
[[ "$NIGHT_PRODUCT_MK" =~ ^device/[a-zA-Z0-9_./-]+\.mk$ ]]
[[ "$NIGHT_PRODUCT_MK" != *..* ]]
command -v repo >/dev/null
mkdir -p "$PIXEL_WORKSPACE"
cd "$PIXEL_WORKSPACE"
repo init -u https://github.com/PixelOS-AOSP/android_manifest.git -b 9a1763be2da6f2763fefac2f0d6e9d381bedbcb8 --git-lfs
repo sync -c -j "${SYNC_JOBS:-4}"
repo manifest -r -o nightx-source-lock.xml
test -f "$NIGHT_PRODUCT_MK"
test ! -L "$NIGHT_PRODUCT_MK"
bash "$root/tools/stage_night_rom.sh"
printf '\n$(call inherit-product, vendor/nightx/night_apps.mk)\n' >> "$NIGHT_PRODUCT_MK"
source build/envsetup.sh
breakfast "$PIXEL_DEVICE"
m pixelos
test -n "$ANDROID_PRODUCT_OUT"
test -s "$ANDROID_PRODUCT_OUT/system.img"
test -s "$ANDROID_PRODUCT_OUT/product.img"
mkdir -p "$NIGHT_OUTPUT"
for part in system product; do
    image="$ANDROID_PRODUCT_OUT/$part.img"
    digest=$(sha256sum "$image" | cut -d ' ' -f 1)
    python3 "$root/tools/package_night_system.py" --source "$image" --output "$NIGHT_OUTPUT/night-$part.img.gz" --sha256 "$digest"
done
cp nightx-source-lock.xml "$NIGHT_OUTPUT/"
(cd "$NIGHT_OUTPUT" && sha256sum night-*.img.gz > SHA256SUMS)
