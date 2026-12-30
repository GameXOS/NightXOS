#!/usr/bin/env bash
set -euo pipefail
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
cd "$tmp"
name=NIGHTXOS-Aurora-Lineage24.img.gz
curl --proto '=https' --proto-redir '=https' --fail --location --silent --show-error --retry 2 --max-filesize 1149144012 \
 "https://github.com/GameXOS/NightXOS/releases/download/v0.5.79.2/$name" -o "$name"
echo "b1cacfc9990daa32ea7b2817837620c6981f081dfa25209be85934fc2f97b344  $name" | sha256sum -c -
gzip -dc "$name" > guest.img
echo "dd1d3e8c8a9907d2d21b1f745efc28543083e2e0f2b25e648eb29688fae119d2  guest.img" | sha256sum -c -
e2fsck -fn guest.img
debugfs -R 'stats' guest.img 2>/dev/null | grep 'Filesystem features'
