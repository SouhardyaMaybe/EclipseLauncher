# SkinWalker

SkinWalker is an Android library module for EclipseLauncher's 3D model viewer. It is **not another application**. The app depends on `:skinwalker`, and `SkinCustomizationDialog` renders through `SkinWalkerPlayer`.

## Exact-copy policy

Everything under `reference/` is a byte-for-byte copy from:

`../../ref/dev.horizon.android.debug/src/` (relative to this SkinWalker directory)

Do not edit files under `reference/`. Compilable managed sources live separately under `src/main/`, so the original reference copies remain auditable.

## Exact reference content

- 16 renderer/model/motion/animation files under `reference/java/dev/obsidianreborn/android/ui/launcher/`.
- 20 PlayPage/emote-picker files under `reference/java/dev/obsidianreborn/android/ui/`, including `EmotePoseIcon` and its associated synthetic lambdas.
- `reference/resources/package_1/res/drawable/ic_mc_emote.xml`.

The unrelated launch-intro and advertising classes in `ui/launcher/` were deliberately not copied. These exact decompiled inputs include JADX stubs and synthetic references; they are not the sources compiled by Gradle.

## Managed compilable content

- `src/main/java/me/shadow/eclipselauncher/skinwalker/` contains the managed Kotlin renderer, model loader, motion/animation classes, `SkinWalkerPlayer`, and reference pixel-pose `EmotePoseIcon`.
- `src/main/assets/models/player_models.json` is EclipseLauncher's existing JSON model data, moved into the library without changing its geometry or UVs.
- `src/main/res/drawable/ic_mc_emote.xml` is the managed copy of the reference toggle drawable.

The reference loader opens `models/player_models.json`, but no such asset exists anywhere in the supplied `dev.horizon.android.debug` tree. The JSON described above therefore comes from EclipseLauncher, not from the reference snapshot; it is not represented as reference-extracted data.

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

The script checks every copied reference file against both `SHA256SUMS` and the original reference source. If the reference is elsewhere, pass its `src` directory as the first argument:

```bash
./verify-reference.sh /path/to/dev.horizon.android.debug/src
```

`REFERENCE_SOURCES.tsv` records each original path, copied path, and expected SHA-256 hash. The verifier covers only the 37 exact snapshots under `reference/`; managed buildable sources are reviewed and tested through EclipseLauncher CI.
