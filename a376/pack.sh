#!/bin/bash
set -euo pipefail
echo 'b5ba484da0cbeba91af0fa94ab90720a70d2e8593f2effc23263d3327584e076  aurora/Aurora.apk' | sha256sum -c -
mkdir -p pc17/out guest
cp aurora/Aurora.apk pc17/out/Desktop.apk
bash pc17/patch.sh
mvname=guest/NIGHTXOS-Aurora-Lineage24.img.gz
ln pc17/out/NIGHTXOS-arm64-experimental.img.gz "$mvname"
cmp aurora/Aurora.apk pc17/out/readback.apk
debugfs -R 'ea_list /system/product/app/NightDesktop/Desktop.apk' pc17/out/Lineage17.img 2>/dev/null | grep 'u:object_r:system_file:s0'
python3 a376/pin.py
