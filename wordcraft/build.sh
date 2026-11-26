#!/usr/bin/env bash
# Builds the signed WordCraft APK from an upstream checkout. Run by .github/workflows/build.yml with
# UP (upstream checkout), OVERLAY (this repository), CODE and NAME (version), KEYSTORE and APK_OUT;
# the key passwords come as ORG_GRADLE_PROJECT_CRAFT_* variables.
set -euo pipefail
NDK=30.0.16248370

cp -r "$OVERLAY/wordcraft/app-android" "$UP/apps/wordcraft-android"
git -C "$UP" apply --3way "$OVERLAY/wordcraft/engine.patch"

# Interface catalogs and language data at the revision this release pins. The app reads the
# device language's catalogs at run time; some locales (sk) have no shared catalog yet.
export CRAFT_I18N_DIR="$RUNNER_TEMP/craft-i18n"
git clone -q --filter=blob:none --no-checkout https://github.com/storytold/craft-i18n.git "$CRAFT_I18N_DIR"
git -C "$CRAFT_I18N_DIR" checkout -q "$(tr -d '[:space:]' < "$UP/craft-i18n.rev")"
assets="$UP/apps/wordcraft-android/app/src/main/assets/i18n"
for d in "$CRAFT_I18N_DIR"/locales/*/; do
  [ -f "$d/wordcraft.tsv" ] || continue
  loc=$(basename "$d"); mkdir -p "$assets/$loc"
  cp "$d/wordcraft.tsv" "$assets/$loc/"
  if [ -f "$d/common.tsv" ]; then cp "$d/common.tsv" "$assets/$loc/"; fi
done
test -f "$assets/it/wordcraft.tsv"

"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --install "ndk;$NDK" < <(yes) | tail -1
cd "$UP"
cargo test -q -p wordcraft-android
cd apps/wordcraft-android
./gradlew --no-daemon -q testReleaseUnitTest assembleRelease -Pabis=arm64-v8a \
  -PCRAFT_KEYSTORE="$KEYSTORE" -PcraftVersionCode="$CODE" -PcraftVersionName="$NAME"
cp app/build/outputs/apk/release/app-release.apk "$APK_OUT"
