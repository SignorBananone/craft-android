# craft-android

> [!WARNING]
> **Unofficial builds for personal use only.** This repository is not affiliated with, endorsed or
> supported by storytold or by the authors of the ports listed below. The Android port was adapted
> with the help of a large language model (Claude, by Anthropic), so the code may contain mistakes.
> The software is provided "as is", without warranty of any kind; I accept no liability for
> malfunctions, data loss or any other damage arising from its use. Use it at your own risk. Issues
> are disabled and there is no support or maintenance commitment.

Personal Android builds of [WordCraft](https://github.com/storytold/wordcraft), compiled from the
official source and signed with my own key. The engine is the original Rust one; the Android
interface is Kotlin (Jetpack Compose) on top of it, through a JNI bridge.

## Sources

- **WordCraft** by storytold: [storytold/wordcraft](https://github.com/storytold/wordcraft) (MIT or
  Apache-2.0). The engine, the file formats and everything outside the Android app.
- **Interface translations** by the craft-i18n contributors:
  [storytold/craft-i18n](https://github.com/storytold/craft-i18n) (MIT or Apache-2.0), at the
  revision each WordCraft release pins.
- **WordCraft Android port** by VenTheZone: [VenTheZone/wordcraft](https://github.com/VenTheZone/wordcraft),
  `apps/wordcraft-android` and its engine additions, tag `android-v0.1.3`, commit `83d5c2a4`
  (MIT or Apache-2.0).

## What is here

- `wordcraft/app-android/`: the Android app (Kotlin) and the JNI bridge crate (`src/`), from
  VenTheZone's port. Changes made here:
  - the version comes from the upstream release;
  - e-ink friendly: 56 dp buttons and tabs, 32 dp icons, 18 sp text, larger menus, and active
    buttons, the open tab and the open File menu drawn inverted (black on white shows on e-ink, a
    pale tint does not);
  - the interface follows the device language with craft-i18n's catalogs (`I18n.kt`), which the
    build bundles for every language; text without a translation stays in English;
  - a bridge test for Bold at a bare caret; `smoke.sh` (emulator) removed.
- `wordcraft/engine.patch`: the engine additions the app needs (pen toggle, clipboard counter,
  page render key and options, Android system fonts), about 330 lines, from the same port.

## How it works

Every Monday (or by hand from *Actions › wordcraft-android › Run workflow*),
`.github/workflows/wordcraft.yml`:

1. reads the latest official `storytold/wordcraft` release and stops if it is already built here;
2. checks out that release, copies `wordcraft/app-android` to `apps/wordcraft-android`, applies
   `wordcraft/engine.patch` and bundles the craft-i18n catalogs the release pins;
3. runs the bridge and app unit tests, builds the signed arm64 APK and publishes it as release
   `wordcraft-vX.Y.Z` (a run with *publish* off keeps the APK as a workflow artifact instead).

If an upstream release breaks the patch, the run fails and has to be fixed by hand.

## Installing

With [Obtainium](https://github.com/ImranR98/Obtainium): add this repository's URL and filter release
titles with the regular expression `^WordCraft`.

## Signing

Repository secrets `ANDROID_KEYSTORE_B64` (PKCS12 keystore in base64, alias `craft`) and
`ANDROID_KEYSTORE_PASSWORD`. The key is not in the repository.

## Licence

MIT or Apache-2.0, at your option, like WordCraft and VenTheZone's port (`LICENSE-MIT`,
`LICENSE-APACHE`). Names and logos of WordCraft and storytold belong to their owners and are used
here only to say where the code comes from.
