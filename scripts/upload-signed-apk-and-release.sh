#!/bin/sh

# Attach the signed APK to the release and publish it.

set -eu

cd "$(git rev-parse --show-toplevel)"

name=$(./gradlew -q printName)
tag=$(git describe --exact-match)

gh release upload "$tag" "dist/${name}-${tag}.apk" "dist/${name}-${tag}.apk.sha256"
gh release delete-asset "$tag" "${name}-${tag}-unsigned.apk" --yes
gh release delete-asset "$tag" "${name}-${tag}-unsigned.apk.sha256" --yes
gh release edit "$tag" --draft=false
