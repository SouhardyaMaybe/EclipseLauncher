# SkinWalker

SkinWalker is an Android library module for EclipseLauncher's 3D model viewer. It is **not another application**. The app depends on `:skinwalker`, and `SkinCustomizationDialog` renders through `SkinWalkerPlayer`.

## Exact-copy policy

Everything under `reference/` is a byte-for-byte copy from:

`../../ref/dev.horizon.android.debug/src/` (relative to this SkinWalker directory)

The model asset under `reference/assets/models/player_models.json` is copied byte-for-byte from the official reference APK (see below).

Do not edit files under `reference/`. Compilable managed sources live separately under `src/main/`, so the original reference copies remain auditable.

## Exact reference content

- 16 renderer/model/motion/animation files under `reference/java/dev/obsidianreborn/android/ui/launcher/`.
- 3 frame-pacing/power-save files under `reference/java/dev/obsidianreborn/android/ui/background/`.
- 20 PlayPage/emote-picker files under `reference/java/dev/obsidianreborn/android/ui/`, including `EmotePoseIcon` and its associated synthetic lambdas.
- `reference/resources/package_1/res/drawable/ic_mc_emote.xml`.
- `reference/assets/models/player_models.json`, extracted from `Obsidian-0.6.0-beta.2-arm64-v8a.apk`:
  - APK SHA-256: `a0741d171b754bf42623b02d0474e1512c59bd43bd55bf5a876f3e2ad5043742`
  - Asset SHA-256: `8167989cd89a78651b94b3f152bd9017a26f8fac776ae0c039cac8c39e838aec`
  - Asset path: `assets/models/player_models.json`
  - Asset size: 19,244 bytes

The unrelated launch-intro and advertising classes in `ui/launcher/` were deliberately not copied. These exact decompiled inputs include JADX stubs and synthetic references; they are not the sources compiled by Gradle.

## Managed compilable content

- `src/main/java/me/shadow/eclipselauncher/skinwalker/` contains the managed Kotlin renderer, model loader, motion/animation classes, `SkinWalkerPlayer`, and reference pixel-pose `EmotePoseIcon`.
- `src/main/assets/models/player_models.json` is the exact APK-extracted reference asset. Its UVs are normalized (`0..1`), matching the reference renderer.
- `src/main/res/drawable/ic_mc_emote.xml` is the managed copy of the reference toggle drawable.

## Integration

- `settings.gradle.kts` includes `:skinwalker`.
- `app/build.gradle.kts` adds `implementation(project(":skinwalker"))`.
- `SkinCustomizationDialog` imports `SkinWalkerPlayer`, `EmotePoseIcon`, motion/animation types, and the existing test tags from `me.shadow.eclipselauncher.skinwalker`.
- Existing canvas, fullscreen, emote-toggle, and picker-list tags are preserved for dialog tests.

## Integrity verification

Run:

```bash
./verify-reference.sh
```

The script checks every copied reference file against both `SHA256SUMS` and the original reference source, verifies the APK-extracted asset hash, and checks that the runtime asset is byte-identical to the reference copy. If the reference is elsewhere, pass its `src` directory as the first argument:

```bash
./verify-reference.sh /path/to/dev.horizon.android.debug/src
```

`REFERENCE_SOURCES.tsv` records each original path, copied path, and expected SHA-256 hash. The verifier covers all 41 exact snapshots under `reference/`; managed buildable sources are reviewed and tested through EclipseLauncher CI.
