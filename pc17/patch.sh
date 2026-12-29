#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
img=out/Lineage17.img
base=../guest-images/OneOS_LineageOS24_OnePlus15
if [[ ! -e $img ]]; then
  curl -fLsS --retry 2 "$(jq -r '.urls[0]' "$base/source.json")" -o out/source.gz
  echo "$(jq -r .sha256 "$base/source.json")  out/source.gz" | sha256sum -c -
  gzip -dc out/source.gz > "$img"
fi
echo "f1ce7c1add2dae73c681b29ccb86068864d5f42886bc1c22d249891f3bdf6261  $img" | sha256sum -c -
media=/system/product/media/bootanimation.zip
app=/system/product/app/NightDesktop
printf 'u:object_r:system_file:s0\0' >out/context
{
 echo "rm $media"
 echo "write bootanimation.zip $media"
 echo "mkdir $app"
 echo "write out/Desktop.apk $app/Desktop.apk"
 files=("$media" "$app" "$app/Desktop.apk")
 if [[ -s out/NightSetup.apk ]]; then
   overlay=/system/product/overlay/NightSetup.apk
   echo "write out/NightSetup.apk $overlay"
   echo "dump $overlay out/overlay-check.apk"
   files+=("$overlay")
 fi
 for file in "${files[@]}"; do
   echo "ea_set -f out/context $file security.selinux"
   echo "set_inode_field $file uid 0"
   echo "set_inode_field $file gid 0"
   mode=0100644
   if [[ $file == "$app" ]]; then mode=040755; fi
   echo "set_inode_field $file mode $mode"
 done
 echo "dump $media out/readback.zip"
 echo "dump $app/Desktop.apk out/readback.apk"
} >out/changes
debugfs -w -f out/changes "$img"
cmp bootanimation.zip out/readback.zip
cmp out/Desktop.apk out/readback.apk
if [[ -s out/NightSetup.apk ]]; then cmp out/NightSetup.apk out/overlay-check.apk; fi
e2fsck -fn "$img"
gzip -1nc "$img" >out/NIGHTXOS-arm64-experimental.img.gz
sha256sum out/NIGHTXOS*.gz >out/SHA256SUMS
