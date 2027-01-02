#!/bin/sh

# Generate the app keystore (single RSA 4096 key, 30-year validity).
# The keystore is created in the repository root as <app name>.jks and
# its path is printed. Passwords are prompted. Back it up offline.

set -eu

cd "$(git rev-parse --show-toplevel)"

name=$(./gradlew -q printName)

ks="${name}.jks"
[ ! -e "$ks" ] || { echo "ERROR: $ks already exists - refusing to overwrite" >&2; exit 1; }

keytool -genkeypair \
  -keystore "$ks" \
  -alias "$name" \
  -keyalg RSA -keysize 4096 \
  -validity 10950 \
  -dname "CN=$name"

echo "Keystore created: $ks (alias: $name) - back it up offline, it cannot be regenerated."
