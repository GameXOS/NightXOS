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
PIXEL_WORKSPACE=$(realpath "$PIXEL_WORKSPACE")
NIGHT_OUTPUT=$(realpath -m "$NIGHT_OUTPUT")
NIGHT_APK=$(realpath "$NIGHT_APK")
export PIXEL_WORKSPACE NIGHT_APK NIGHT_OUTPUT
test ! -e "$NIGHT_OUTPUT"
cd "$PIXEL_WORKSPACE"
repo init -u https://github.com/PixelOS-AOSP/android_manifest.git -b 9a1763be2da6f2763fefac2f0d6e9d381bedbcb8 --git-lfs
repo sync -c -j "${SYNC_JOBS:-4}"
source build/envsetup.sh
breakfast "$PIXEL_DEVICE"
repo manifest -r -o nightx-source-lock.xml
test -f "$NIGHT_PRODUCT_MK"
test ! -L "$NIGHT_PRODUCT_MK"
case "$(realpath "$NIGHT_PRODUCT_MK")" in
    "$PIXEL_WORKSPACE"/device/*) ;;
    *) echo "Product makefile escapes device source tree" >&2; exit 1 ;;
esac
if grep -Fq 'vendor/nightx/night_apps.mk' "$NIGHT_PRODUCT_MK"; then
    echo "Product already contains NightXOS integration" >&2; exit 1
fi
bash "$root/tools/stage_night_rom.sh"
printf '\n$(call inherit-product, vendor/nightx/night_apps.mk)\n' >> "$NIGHT_PRODUCT_MK"
# Reload product configuration after adding the NightXOS package list.
breakfast "$PIXEL_DEVICE"
packages=$(get_build_var PRODUCT_PACKAGES)
for module in NightLauncher NightBranding; do
    printf '%s\n' "$packages" | tr ' ' '\n' | grep -Fx "$module" >/dev/null
done
m pixelos
test -n "$ANDROID_PRODUCT_OUT"
test -s "$ANDROID_PRODUCT_OUT/system.img"
test -s "$ANDROID_PRODUCT_OUT/product.img"
# Do not label a baseline build as NightXOS if its modules were omitted.
test -s "$ANDROID_PRODUCT_OUT/product/app/NightLauncher/NightLauncher.apk"
overlay=$(find "$ANDROID_PRODUCT_OUT/product/overlay" -type f -name 'NightBranding.apk' -size +0c -print -quit)
test -n "$overlay"
# Record the actual built APK hashes alongside the partition artifacts.
mkdir -p "$NIGHT_OUTPUT"
sha256sum "$ANDROID_PRODUCT_OUT/product/app/NightLauncher/NightLauncher.apk" "$overlay" > "$NIGHT_OUTPUT/built-apps.sha256"
mkdir -p "$NIGHT_OUTPUT"
for part in system product; do
    image="$ANDROID_PRODUCT_OUT/$part.img"
    digest=$(sha256sum "$image" | cut -d ' ' -f 1)
    python3 "$root/tools/package_night_system.py" --source "$image" --output "$NIGHT_OUTPUT/night-$part.img.gz" --sha256 "$digest"
done
cp nightx-source-lock.xml "$NIGHT_OUTPUT/"
(cd "$NIGHT_OUTPUT" && sha256sum night-*.img.gz > SHA256SUMS && sha256sum -c SHA256SUMS)
