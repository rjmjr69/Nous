#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -d "$SCRIPT_DIR/AetherAI/app" ]; then
  PROJ_DIR="$SCRIPT_DIR/AetherAI"
elif [ -d "$SCRIPT_DIR/app" ]; then
  PROJ_DIR="$SCRIPT_DIR"
else
  echo "Error: Could not find AetherAI/app directory."
  exit 1
fi

echo "==> Checking Java..."
java -version

echo "==> Checking Android SDK..."
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
if [ ! -d "$SDK_DIR" ]; then
  echo "Android SDK not found at $SDK_DIR."
  echo "Install Android Studio or command-line tools (platforms;android-35 and build-tools;35.0.0), or push to GitHub main to build via GitHub Actions."
  exit 1
fi
export ANDROID_HOME="$SDK_DIR"
export ANDROID_SDK_ROOT="$SDK_DIR"

echo "==> Running Full/Lite unit tests, lint and Debug APK assembly..."
chmod +x "$PROJ_DIR/gradlew"
TASKS=(
  testFullDebugUnitTest
  testLiteDebugUnitTest
  lintFullDebug
  lintLiteDebug
  assembleFullDebug
  assembleLiteDebug
)

if [[ -n "${AETHER_KEYSTORE_PATH:-}" &&
      -n "${AETHER_STORE_PASSWORD:-}" &&
      -n "${AETHER_KEY_ALIAS:-}" &&
      -n "${AETHER_KEY_PASSWORD:-}" &&
      -f "${AETHER_KEYSTORE_PATH}" ]]; then
  echo "==> Complete release signing configuration found; including signed Release APK assembly."
  TASKS+=(assembleFullRelease assembleLiteRelease)
else
  echo "==> Release signing configuration is incomplete; skipping signed Release APKs. Debug builds and tests remain available."
fi

"$PROJ_DIR/gradlew" "${TASKS[@]}" --no-daemon --stacktrace

echo "==> Build complete! APKs:"
find "$PROJ_DIR/app/build/outputs/apk" -name "*.apk" -print
