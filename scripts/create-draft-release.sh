#!/bin/sh

# Create a draft GitHub release for the tag at HEAD, with the unsigned APK.

set -eu

cd "$(git rev-parse --show-toplevel)"

name=$(./gradlew -q printName)
tag=$(git describe --exact-match)

gh release create "$tag" --draft --generate-notes \
  "dist/${name}-${tag}-unsigned.apk" "dist/${name}-${tag}-unsigned.apk.sha256"
