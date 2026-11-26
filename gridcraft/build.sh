#!/usr/bin/env bash
# Builds the signed GridCraft APK from an upstream checkout: Murdock011's native (egui) Android host
# and phone layout, as android.patch over the upstream release. Run by .github/workflows/build.yml
# with UP, OVERLAY, CODE, NAME, KEYSTORE and APK_OUT; key passwords as ORG_GRADLE_PROJECT_CRAFT_*.
set -euo pipefail
NDK=27.2.12479018

git -C "$UP" apply --3way "$OVERLAY/gridcraft/android.patch"
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --install "ndk;$NDK" < <(yes) | tail -1
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/$NDK"
cd "$UP"
cargo ndk -t arm64-v8a -o packaging/android-native/app/src/main/jniLibs build --release -p gridcraft-android
cd packaging/android-native
./gradlew --no-daemon -q assembleRelease \
  -PCRAFT_KEYSTORE="$KEYSTORE" -PcraftVersionCode="$CODE" -PcraftVersionName="$NAME"
cp app/build/outputs/apk/release/app-release.apk "$APK_OUT"
