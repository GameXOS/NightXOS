#!/usr/bin/env bash
set -euo pipefail
umask 077
repo=GameXOS/NightXOS
gh auth status
gh api "repos/$repo" --jq '.permissions.admin' | grep -qx true
existing=$(gh secret list --repo "$repo" --json name --jq '.[].name')
if grep -q '^NIGHTX_FDROID_' <<< "$existing"; then
  echo 'Existing F-Droid secrets detected; refusing to replace them.' >&2
  exit 1
fi
dir="$HOME/nightxos-fdroid-signing"
mkdir -p "$dir"
chmod 700 "$dir"
ks="$dir/repo.p12"
test ! -e "$ks" && test ! -e "$dir/password.txt"
pass=$(openssl rand -hex 32)
printf '%s\n' "$pass" > "$dir/password.txt"
export NIGHTX_PASS="$pass"
keytool -genkeypair -storetype PKCS12 -keystore "$ks" -alias nightxrepo -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=NightXOS F-Droid Repository' -storepass:env NIGHTX_PASS
keytool -exportcert -keystore "$ks" -alias nightxrepo -storepass:env NIGHTX_PASS | openssl dgst -sha256 | tee "$dir/certificate-sha256.txt"
base64 < "$ks" | tr -d '\n' | gh secret set NIGHTX_FDROID_KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$pass" | gh secret set NIGHTX_FDROID_PASSWORD --repo "$repo"
unset NIGHTX_PASS pass
echo "Keep the private backup in $dir secure."
