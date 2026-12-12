# Dynamic color diagnostic (debug builds only)

No debug UI is shown in the app. Debug builds log copyable accent values to logcat on startup/resume and wallpaper-color changes:

```bash
adb logcat -s DynamicColors:I
```

Example fields:

```text
resume: accent1_500=#FF123456, accent2_500=#FF234567, accent3_500=#FF345678, neutral1_500=#FF456789
```

Record the line before changing wallpaper and the new `wallpaper-listener` line after changing it. If the values do not change, the device skin is not updating Material You accents. In that case the app uses `WallpaperManager`'s primary color through `schemeFromSeed`; if they do change, the normal Material3 `dynamicLightColorScheme` / `dynamicDarkColorScheme` result has priority.

## Existing behavior trace

- Theme choices are `DYNAMIC` and `URBAN` (`data/SettingsStore.kt:28`). Dynamic is the default (`:161-162`). The UI action is `SettingsScreen.kt:292`, and `EclipseApp.kt:144` collects the same StateFlow before `EclipseTheme` at `:216`.
- On Android 12+, `Theme.kt` resolves system colors with `dynamicLightColorScheme` or `dynamicDarkColorScheme` from the resolved Material3 artifact. Urban always uses its fixed palette. Older devices use the existing Eclipse static light/dark palettes, not wallpaper seeds.
- `Theme.kt` now re-evaluates on configuration changes, resume, and `WallpaperManager.OnColorsChangedListener`. The listener is registered for `FLAG_SYSTEM` and removed on dispose. `getWallpaperColors` is performed off the UI thread; no storage permission is needed for this API.
- `schemeFor` chooses: system dynamic scheme (API 31+) → wallpaper seed fallback (API 27+) when wallpaper changes but accent snapshots stay unchanged → Eclipse static fallback. `ThemeColorSchemeTest` verifies the complete role mapping and fallback chain.
