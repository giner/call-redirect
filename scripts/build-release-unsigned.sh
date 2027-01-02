#!/bin/sh

# Build the unsigned release APK with checksum.

set -eu

cd "$(git rev-parse --show-toplevel)"

tag=$(git describe --exact-match)

./gradlew "$@" assembleRelease --stacktrace
name=$(./gradlew -q printName)

# Find the apk
set -- app/build/outputs/apk/release/*-unsigned.apk
[ -f "$1" ] || { echo "ERROR: no unsigned release APK found" >&2; exit 1; }
[ $# -eq 1 ] || { echo "ERROR: expected one unsigned release APK, found $#" >&2; exit 1; }
apk=$1

# Copy the apk to ./dist and generate its checksum
mkdir -p dist
cp "$apk" "dist/${name}-${tag}-unsigned.apk"
(cd dist && sha256sum "${name}-${tag}-unsigned.apk" | tee "${name}-${tag}-unsigned.apk.sha256")
