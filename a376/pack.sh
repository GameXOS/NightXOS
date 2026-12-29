#!/bin/bash
set -euo pipefail
echo '0d01d1bf3cff9ff6a76030de5865e6314e27aa8daa6f096f6c4d43b61d26dc2c  aurora/Aurora.apk' | sha256sum -c -
mkdir -p pc17/out guest
cp aurora/Aurora.apk pc17/out/Desktop.apk
echo "20ac2448ecd112baf514dde1aebe5bac4207743077c6e7aec47877862e0f444d  aurora/wizard/NightSetup.apk" | sha256sum -c -
cp aurora/wizard/NightSetup.apk pc17/out/NightSetup.apk
bash pc17/patch.sh
mvname=guest/NIGHTXOS-Aurora-Lineage24.img.gz
ln pc17/out/NIGHTXOS-arm64-experimental.img.gz "$mvname"
cmp aurora/Aurora.apk pc17/out/readback.apk
debugfs -R 'ea_list /system/product/app/NightDesktop/Desktop.apk' pc17/out/Lineage17.img 2>/dev/null | grep 'u:object_r:system_file:s0'
python3 a376/pin.py
