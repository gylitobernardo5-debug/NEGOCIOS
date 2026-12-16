#!/usr/bin/env bash
set -euo pipefail

# Script local para gerar MuribaMarket-debug.apk e MuribaMarket-release.apk em qualquer computador/CI
chmod +x gradlew
sed -i 's/\r$//' gradlew 2>/dev/null || true

if [ ! -f .env ] && [ -f .env.example ]; then
  cp .env.example .env
fi

if [ ! -f debug.keystore ]; then
  if [ -f debug.keystore.base64 ]; then
    base64 -d debug.keystore.base64 > debug.keystore || rm -f debug.keystore
  fi
  if [ ! -s debug.keystore ]; then
    keytool -genkeypair -v \
      -keystore debug.keystore \
      -storepass android \
      -alias androiddebugkey \
      -keypass android \
      -keyalg RSA \
      -keysize 2048 \
      -validity 10000 \
      -dname "CN=Android Debug,O=Android,C=US"
  fi
fi

./gradlew :app:testDebugUnitTest --tests "com.example.MuribaSecurityUnitTest" --tests "com.example.ExampleUnitTest" --no-daemon
./gradlew :app:assembleDebug --no-daemon

mkdir -p dist
cp app/build/outputs/apk/debug/app-debug.apk dist/MuribaMarket-debug.apk

if [ -n "${KEYSTORE_PATH:-}" ] && [ -n "${STORE_PASSWORD:-}" ] && [ -n "${KEY_PASSWORD:-}" ]; then
  ./gradlew :app:assembleRelease --no-daemon
  cp app/build/outputs/apk/release/app-release.apk dist/MuribaMarket-release.apk
fi

echo "APKs gerados em ./dist:"
ls -lh dist/
