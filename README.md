# craft-android

> [!WARNING]
> **Unofficial builds for personal use only.** This repository is not affiliated with, endorsed or
> supported by storytold or by the authors of the ports listed below. The Android ports were adapted
> with the help of a large language model (Claude, by Anthropic), and the GridCraft and DeckCraft
> ports they build on were themselves written by AI agents, so the code may contain mistakes.
> The software is provided "as is", without warranty of any kind; I accept no liability for
> malfunctions, data loss or any other damage arising from its use. Use it at your own risk. Issues
> are disabled and there is no support or maintenance commitment.

Personal Android builds of storytold's [WordCraft](https://github.com/storytold/wordcraft),
[GridCraft](https://github.com/storytold/gridcraft) and [DeckCraft](https://github.com/storytold/deckcraft),
compiled from the official sources and signed with my own key. Each app keeps its original Rust
engine; only the Android host and touch interface are added.

| App | Android interface | Port it comes from |
|---|---|---|
| WordCraft | Kotlin (Jetpack Compose) over the engine, through a JNI bridge | VenTheZone |
| GridCraft | the app's own egui interface with a phone layout, in a native activity | Murdock011 |
| DeckCraft | the app's own egui interface with a phone layout, in a native activity | Murdock011 |

## Sources

- **WordCraft, GridCraft and DeckCraft** by storytold:
  [wordcraft](https://github.com/storytold/wordcraft), [gridcraft](https://github.com/storytold/gridcraft),
  [deckcraft](https://github.com/storytold/deckcraft) (MIT or Apache-2.0). The engines, the file
  formats, the desktop interfaces and everything the ports do not add.
- **Interface translations** for WordCraft by the craft-i18n contributors:
  [storytold/craft-i18n](https://github.com/storytold/craft-i18n) (MIT or Apache-2.0), at the
  revision each WordCraft release pins.
- **WordCraft Android port** by VenTheZone: [VenTheZone/wordcraft](https://github.com/VenTheZone/wordcraft),
  `apps/wordcraft-android` and its engine additions, tag `android-v0.1.3`, commit `83d5c2a4`.
- **GridCraft Android port** by Murdock011:
  [Murdock011/custom-gridcraft-android](https://github.com/Murdock011/custom-gridcraft-android),
  commit `1e96b298` (0.2.0, GridCraft 0.19.1): the native host, the Gradle project and the phone
  layout in `crates/ui-egui`.
- **DeckCraft Android port** by Murdock011:
  [Murdock011/custom-deckcraft-android](https://github.com/Murdock011/custom-deckcraft-android),
  commit `0c06ba66` (0.2.0): the native host, the Gradle project, the phone layout, the recovery
  change in `crates/engine/src/recovery.rs` and egui/egui-winit 0.37 vendored with Android
  keyboard patches. Its base was upstream `main` at `a4674dbd`; four files were merged by hand to
  apply it to v0.19.1.

Both Murdock011 ports were written for 0.19.1; they were carried to upstream v0.20.0 here (merged
with the release, conflicts resolved by hand, the vendored egui moved to storytold/egui `b977090`
as upstream did).

All ports are MIT or Apache-2.0, like the apps.

## What is here

- `wordcraft/app-android/`: the WordCraft Android app (Kotlin) and the JNI bridge crate (`src/`),
  from VenTheZone's port. Changes made here:
  - the version comes from the upstream release;
  - e-ink friendly: 56 dp buttons and tabs, 32 dp icons, 18 sp text, larger menus, and active
    buttons, the open tab and the open File menu drawn inverted (black on white shows on e-ink, a
    pale tint does not);
  - the interface follows the device language with craft-i18n's catalogs (`I18n.kt`), which the
    build bundles for every language; text without a translation stays in English;
  - a bridge test for Bold at a bare caret; `smoke.sh` (emulator) removed;
  - *File › Options…* (`Options.kt`), a full-screen page for touch: the proofing switches, the
    language new documents are written in (the device's by default) with a button to use it for
    the open document, "Also accept English words" (on by default on a device not in English),
    and Hunspell dictionaries imported from `.aff`/`.dic` files picked together (none is bundled:
    English is built in, other languages' dictionaries are mostly GPL);
  - a tap on a word marked by proofing lists its suggestions, Add to Dictionary and Ignore All;
    added words are kept across restarts;
  - Italian strings the craft-i18n catalogs lack, in `assets/i18n/it/android.tsv`.
- `wordcraft/engine.patch`: the engine additions the app needs (pen toggle, clipboard counter,
  page render key and options, Android system fonts), about 330 lines, from the same port, plus
  the "Also accept English words" filter in `crates/layout/src/para/proof.rs` and the proofing
  settings in the page view key (`session/page_view.rs`), so a switch redraws the marks.
  Carried to upstream v0.21.0 here: the engine's `command_for_key` (in `keymap.rs`) stands in
  for the old keymap lookup the bridge used, and new documents start from the Normal template
  (`Session::normal_document`, kept in the app's files folder).
- `gridcraft/android.patch`, `deckcraft/android.patch`: Murdock011's ports as one patch over the
  upstream v0.20.0 release, plus release signing and the upstream version in the Gradle app.
  Each app is labelled "<App> Android" on the device (WordCraft Android, GridCraft Android,
  DeckCraft Android).
  GridCraft's patch also has touch fixes made here, with tests in
  `crates/ui-egui/tests/it/phone_touch_editing.rs` and `phone_touch.rs`:
  - select a column or row by its heading, then drag the line at its edge with a finger to resize
    it (the sheet used to pan); a drag elsewhere on the headings still pans;
  - the square at the selection's bottom-right corner is a fill handle, as in a desktop
    spreadsheet: drag it to copy a formula or continue a series; the dot at the top-left corner
    resizes the selection, also past the opposite corner;
  - while a formula is being written, a drag over the cells picks the range (`A1:A3`);
  - a successful save shows a short message instead of a box to close;
  - a drag that starts on the active cell extends the selection; a drag from other cells pans;
  - the long-press bar shows as many actions as fit on the screen, the rest under More. Its buttons
    are chosen and ordered in *More › Customize…* (any command can be added; Restore Defaults goes
    back to Cut, Copy, Paste, Paste Special, Move, insert and delete rows and columns, sort and
    filter, and the older entries). *Move* moves the selection to the cell tapped next;
  - the touch layout draws cells 25% bigger than the desktop at the same zoom (the zoom saved in
    the file does not change).
- `<app>/build.sh`: applies the app's changes to an upstream checkout and builds the signed APK.

GridCraft has its own translations: pick the language in *File › Options › General › Interface
language*. DeckCraft has no interface translations upstream yet, so it is in English. Both choose
their touch layout when the shorter side of the window is under 600 points: on a large, dense
tablet raise the interface size (GridCraft *View › Interface size* 175%, DeckCraft *Options ›
Interface size* 1.75) to get it.

## How it works

Every Monday (or by hand from *Actions › build › Run workflow*), `.github/workflows/build.yml`
does, for each app:

1. reads the app's latest official release and stops if it is already built here;
2. checks out that release and runs `<app>/build.sh`, which applies the app's Android changes and
   builds the signed arm64 APK (WordCraft also runs its bridge and app unit tests);
3. publishes it as release `<app>-android-vX.Y.Z`, titled "<App> Android vX.Y.Z" (a run with *publish* off keeps the APK as a workflow
   artifact instead).

If an upstream release breaks a patch, that app's run fails and has to be fixed by hand. GridCraft
and DeckCraft change their interfaces often, so their patches are the likeliest to need it.

## Installing

With [Obtainium](https://github.com/ImranR98/Obtainium): add this repository's URL once per app and
filter release titles with the regular expression `^WordCraft Android`, `^GridCraft Android` or
`^DeckCraft Android`.

## Signing

Repository secrets `ANDROID_KEYSTORE_B64` (PKCS12 keystore in base64, alias `craft`) and
`ANDROID_KEYSTORE_PASSWORD`. The key is not in the repository.

## Licence

MIT or Apache-2.0, at your option, like the apps and the ports (`LICENSE-MIT`, `LICENSE-APACHE`).
Names and logos of WordCraft, GridCraft, DeckCraft and storytold belong to their owners and are used
here only to say where the code comes from.
