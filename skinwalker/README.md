# SkinWalker

SkinWalker is an Android library module for EclipseLauncher's interactive 3D player preview. It is not a standalone application. The app depends on `:skinwalker`, and `SkinCustomizationDialog` renders the preview through `SkinWalkerPlayer`.

## Runtime contents

- `src/main/java/me/shadow/eclipselauncher/skinwalker/` contains the player renderer, model loader, motion and frame-pacing logic, animation definitions, pixel-pose icons, and shared test tags.
- `src/main/assets/models/player_models.json` contains classic and slim player geometry with normalized texture coordinates.
- `src/main/res/drawable/ic_mc_emote.xml` contains the emote-toggle icon.

## Integration

- `settings.gradle.kts` includes `:skinwalker`.
- `app/build.gradle.kts` adds `implementation(project(":skinwalker"))`.
- `SkinCustomizationDialog` supplies the decoded skin, model variant, animation, canvas size, and pointer target.
- The dialog owns skin selection and fullscreen state. The player owns rendering, drag and tap gestures, animation time, and motion springs.

## Preview behavior

- Emote animations use the `SkinWalkerPlayer` frame clock and the `SKINWALKER_ANIMATION_SPEED` multiplier.
- The caller controls vertical framing through `modelHeightFraction`.
- Classic and slim models use separate geometry and texture rectangles selected from the same JSON asset.
- The renderer preserves pixel textures, per-face lighting, depth ordering, and the player ground shadow.
- Existing canvas, fullscreen, emote-toggle, and picker-list tags remain available for dialog tests.

## Verification

Build and test only through EclipseLauncher's GitHub Actions workflow. The dialog tests cover fullscreen behavior, emote selection and scrolling, while the JVM tests cover geometry, projection, motion, pacing, playback speed, framing, and model-variant detection.
