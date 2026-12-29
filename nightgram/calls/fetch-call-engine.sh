#!/usr/bin/env bash
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
# Fetch only into a caller-selected fresh directory, outside the APK sources.
dest="${1:?Usage: fetch-call-engine.sh NEW_DIRECTORY}"
test ! -e "$dest"
git clone --no-checkout https://github.com/TGX-Android/Telegram-X.git "$dest"
git -C "$dest" checkout --detach ec7971cf821afc81822eb6e1bfb8d2e668f44e8a
git -C "$dest" submodule update --init --recursive -- app/jni/tgvoip/third_party
test "$(git -C "$dest/app/jni/tgvoip/third_party/tgcalls" rev-parse HEAD)" = f27ba2ebfe24b0baab8e0a5c89650412dcc175de
test "$(git -C "$dest/app/jni/tgvoip/third_party/webrtc" rev-parse HEAD)" = a9720a84a423c78d1fd71f26c574172d4a793649
test -f "$dest/app/jni/tgvoip/CMakeLists.txt"
echo "Pinned call-engine sources fetched; no native build or runtime verification performed."
