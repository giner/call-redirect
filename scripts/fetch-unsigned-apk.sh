#!/bin/sh

# Fetch the unsigned release APK (and its checksum) from the draft release.

set -eu

cd "$(git rev-parse --show-toplevel)"

tag=$(git describe --exact-match)

mkdir -p dist
gh release download "$tag" --dir dist

# Find the checksum
set -- dist/*-"${tag}"-unsigned.apk.sha256
[ -f "$1" ] || { echo "ERROR: no checksum for ${tag} found in dist" >&2; exit 1; }
[ $# -eq 1 ] || { echo "ERROR: expected one checksum for ${tag}, found $#" >&2; exit 1; }

(cd dist && sha256sum -c "$(basename "$1")")
