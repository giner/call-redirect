#!/bin/sh

# Print the F-Droid AllowedAPKSigningKeys value for the app keystore.
# usage: get-key-fingerprint.sh <keystore>   (KSPASS env variable: keystore password; keytool prompts if unset)

set -eu

cd "$(git rev-parse --show-toplevel)"

ks="${1:?usage: get-key-fingerprint.sh <keystore>}"
name=$(./gradlew -q printName)

set --
[ -z "${KSPASS:-}" ] || set -- -storepass:env KSPASS

pem=$(keytool -exportcert -rfc -keystore "$ks" -alias "$name" "$@") ||
  { printf '%s\n' "$pem" >&2; exit 1; }
key=$(printf '%s\n' "$pem" | sed '1d;$d' | tr -d '\r\n' | base64 -d | sha256sum | cut -d' ' -f1)

printf 'AllowedAPKSigningKeys: %s\n' "$key"
