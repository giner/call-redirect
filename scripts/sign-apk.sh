#!/bin/sh

# Sign the unsigned release APK with the app keystore (single-key keystore).
# Downloads the build-tools 34 apksigner on first use and caches it in
# build/ - newer versions break F-Droid's apksigcopier verification:
# https://f-droid.org/en/docs/Reproducible_Builds
# usage: sign-apk.sh <keystore>   (KSPASS env variable: keystore password; prompted if unset)

set -eu

cd "$(git rev-parse --show-toplevel)"

ks="${1:?usage: sign-apk.sh <keystore>}"
tag=$(git describe --exact-match)
name=$(./gradlew -q printName)

apk="dist/${name}-${tag}-unsigned.apk"
[ -f "$apk" ] || { echo "ERROR: no unsigned APK found; build or fetch it first" >&2; exit 1; }

set --
[ -z "${KSPASS:-}" ] || set -- --ks-pass env:KSPASS

# Get the apksigner from build-tools 34 (cached in build/)
dir=build/apksigner-34
if [ ! -d "$dir" ]; then
  curl -fsSL -o build/build-tools_r34-linux.zip \
    https://dl.google.com/android/repository/build-tools_r34-linux.zip
  unzip -q build/build-tools_r34-linux.zip -d "$dir"
fi
signer=$(echo "$dir"/*/lib/apksigner.jar)
[ -f "$signer" ] || { echo "ERROR: apksigner.jar not found under $dir" >&2; exit 1; }

java -cp "$signer" com.android.apksigner.ApkSignerTool sign \
  --ks "$ks" "$@" \
  --out "dist/${name}-${tag}.apk" "$apk"

(cd dist && sha256sum "${name}-${tag}.apk" | tee "${name}-${tag}.apk.sha256")
java -cp "$signer" com.android.apksigner.ApkSignerTool verify --print-certs "dist/${name}-${tag}.apk"
