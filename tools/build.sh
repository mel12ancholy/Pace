#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TC="$ROOT/.toolchain"

export JAVA_HOME="$TC/jdk"
export ANDROID_HOME="$TC/android-sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export GRADLE_USER_HOME="$TC/gradle-home"
export ANDROID_USER_HOME="$TC/android-home"
export TMPDIR="$TC/tmp"
mkdir -p "$GRADLE_USER_HOME" "$ANDROID_USER_HOME" "$TMPDIR" "$ROOT/dist"
export TEMP="$(cygpath -w "$TMPDIR")"
export TMP="$TEMP"

cd "$ROOT"
"$TC/gradle-8.7/bin/gradle" --no-daemon assembleRelease

VERSION="$(awk -F"'" '/versionName/ {print $2; exit}' app/build.gradle)"
OUT="$ROOT/dist/MarathonPace-v${VERSION}.apk"
cp "$ROOT/app/build/outputs/apk/release/app-release.apk" "$OUT"

echo
echo "APK: $OUT"
ls -lh "$OUT"
sha256sum "$OUT"
