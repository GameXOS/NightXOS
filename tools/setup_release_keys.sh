#!/usr/bin/env bash
# Run interactively in a trusted Codespace; never commit generated keys.
set -euo pipefail
umask 077
repo=GameXOS/NightXOS
command -v gh >/dev/null
command -v openssl >/dev/null
# Use an interactive administrator login, not the Codespace repository token.
unset GH_TOKEN GITHUB_TOKEN
gh auth status
gh api "repos/$repo" --jq '.permissions.admin' | grep -Fx true
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
for purpose in REVIEW RELEASE; do
  secret="NIGHTX_${purpose}_SIGNING_KEY"
  variable="NIGHTX_${purpose}_PUBLIC_KEY"
  if gh secret list --repo "$repo" --json name --jq '.[].name' | grep -Fx "$secret" >/dev/null || gh variable list --repo "$repo" --json name --jq '.[].name' | grep -Fx "$variable" >/dev/null; then
    echo "Existing key configuration for $purpose; refusing to overwrite." >&2
    exit 1
  fi
done
for purpose in REVIEW RELEASE; do
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out "$tmp/$purpose.pem"
  openssl pkey -in "$tmp/$purpose.pem" -pubout -out "$tmp/$purpose.pub"
  printf 'NightXOS signing probe\n' > "$tmp/probe"
  openssl dgst -sha256 -sign "$tmp/$purpose.pem" -out "$tmp/probe.sig" "$tmp/probe"
  openssl dgst -sha256 -verify "$tmp/$purpose.pub" -signature "$tmp/probe.sig" "$tmp/probe"
  gh secret set "NIGHTX_${purpose}_SIGNING_KEY" --repo "$repo" < "$tmp/$purpose.pem"
  gh variable set "NIGHTX_${purpose}_PUBLIC_KEY" --repo "$repo" < "$tmp/$purpose.pub"
done
echo "Signing keys configured. Boot and distribution approvals remain separate."
