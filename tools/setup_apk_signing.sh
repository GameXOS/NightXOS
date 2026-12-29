#!/usr/bin/env bash
set -euo pipefail
umask 077
repo=GameXOS/NightXOS
gh auth status
gh api "repos/$repo" --jq '.permissions.admin' | grep -qx true
existing=$(gh secret list --repo "$repo" --json name --jq '.[].name')
if grep -q '^NIGHTX_APK_' <<< "$existing"; then
  echo 'Existing signing secrets detected; refusing to replace them.' >&2
  exit 1
fi
dir="$HOME/nightxos-signing"
mkdir -p "$dir"
chmod 700 "$dir"
ks="$dir/nightxos-release.jks"
if [[ -e "$ks" || -e "$dir/password.txt" ]]; then
  echo "Existing local signing backup detected; refusing to overwrite." >&2
  exit 1
fi
pass=$(openssl rand -hex 32)
printf '%s\n' "$pass" > "$dir/password.txt"
export NIGHTX_PASS="$pass"
keytool -genkeypair -storetype JKS -keystore "$ks" -alias nightxos -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=NightXOS' -storepass:env NIGHTX_PASS -keypass:env NIGHTX_PASS
keytool -exportcert -keystore "$ks" -alias nightxos -storepass:env NIGHTX_PASS | openssl dgst -sha256 | tee "$dir/certificate-sha256.txt"
base64 < "$ks" | tr -d '\n' | gh secret set NIGHTX_APK_KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$pass" | gh secret set NIGHTX_APK_KEYSTORE_PASSWORD --repo "$repo"
printf '%s' "$pass" | gh secret set NIGHTX_APK_KEY_PASSWORD --repo "$repo"
unset NIGHTX_PASS pass
echo "Keep the private backup in $dir secure. Do not share or commit it."
