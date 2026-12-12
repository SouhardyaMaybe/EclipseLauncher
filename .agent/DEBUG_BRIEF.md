# Follow-up resolution — system bars, dynamic theme, and M3 scope

## Final verification
- Branch: `wip/system-bars`, final commit `05f866c`; `origin/main` remains `a4c6eadd` and no red work was merged.
- Full green CI: https://github.com/SouhardyaMaybe/EclipseLauncher/actions/runs/48959779220
- Debug APK artifact: `16610583327`; test reports: `16611085024`.

## System bars — resolved
The direct hide path was SkinCustomizationDialog fullscreen. No fullscreen theme flags, `systemUiVisibility`, `FLAG_FULLSCREEN`, `systemBarsBehavior`, or `configChanges` were present. MainActivity splash/edge-to-edge and Activity resume/focus/config also needed reapplication.

`SystemBarsOwner` now owns the single policy `visible = !isFullscreenModel`. MainActivity provides one `WindowSystemBarsController` through CompositionLocal and reapplies on resume, focus gain, configuration changes, and splash exit. Pause skips window work. Dialog enter/exit/dispose only reports state. `WindowSystemBarsController` is the only direct hide/show adapter; no transient-by-swipe behavior is configured.

Robolectric no longer asserts platform visibility. Fake-controller tests cover enter, exit, dismiss/dispose, configuration, pause/resume, focus gain, and splash exit; the real dialog is tested through CompositionLocal wiring. CI 48934262528 green on the second allowed system-bars run.

## Dynamic Material You — implementation and limits
- Theme options are DYNAMIC (default) and URBAN. `SettingsScreen.kt:292` writes SettingsStore; its StateFlow at `SettingsStore.kt:46` is collected at `EclipseApp.kt:144` and reaches `EclipseTheme` at `:216`.
- Android 12+ uses Material3 `dynamicLightColorScheme` / `dynamicDarkColorScheme`. Urban is fixed. Older devices use hard-coded Eclipse static fallback palettes, not wallpaper seeds.
- `Theme.kt` re-evaluates on configuration changes, resume, and `WallpaperManager.OnColorsChangedListener`. Wallpaper colors are read off the UI thread; listener removal is on dispose.
- Debug-only logcat tag `DynamicColors` reports accent1_500, accent2_500, accent3_500, and neutral1_500 using `ApplicationInfo.FLAG_DEBUGGABLE`, never normal UI. See `docs/DYNAMIC_COLOR_DEBUG.md`.
- Fallback chain: system dynamic scheme (API 31+) -> wallpaper primary seed (API 27+) when wallpaper changes but accent snapshots are unchanged -> Eclipse static palette. `schemeFromSeed` keeps readable accent contrast. System dynamic colors have priority when accents do change.
- Pure tests cover all modes, exact role mapping, fallback chain, API levels, and seed contrast. Actual wallpaper/OEM behavior remains phone-unverified.

## Confirmed M3 work — complete
- Loading: all spinners were already M3 `CircularProgressIndicator` or expressive `LoadingIndicator`; preserved with real visibility/source contracts. Mod-loader PNG branding kept.
- Progress: `RealDownloadProgress` uses the lambda overload with real values; no deprecated Float overload remains.
- Toggles: whole rows use correct Switch/Checkbox/RadioButton roles and one callback; M3 visuals preserved.
- Slider: `SliderState` provides live values and one finished callback on release; range/step/label behavior preserved.
- Confirmed directional icons use AutoMirrored equivalents.
- `docs/M3_ELEMENT_AUDIT.md` distinguishes resolved deprecations from intentional native/custom elements. Zero-non-M3 proof remains NO by design: native WebView/Toasts/platform chrome, generic Dialog containers, and hand-built shells were not in migration scope.

## Evidence not claimed
No phone-specific visual/performance claim is made. Splash 450 ms, theme 1000 ms, badge counts, cape validation, dynamic fallback, system-bar lifecycle, and M3 semantics are source/test/CI verified. Wallpaper behavior, exact visuals, and bar appearance still require the user's device steps.
