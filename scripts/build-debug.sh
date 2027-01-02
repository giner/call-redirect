#!/bin/sh

# Build the debug APK

set -eu

cd "$(git rev-parse --show-toplevel)"
./gradlew "$@" assembleDebug
