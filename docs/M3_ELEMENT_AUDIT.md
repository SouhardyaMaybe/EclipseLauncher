# Material 3 element audit

## Basis and verdict

Resolved UI stack: `androidx.compose.material3:material3:1.5.0-beta02` and Material Icons Extended, pinned in `gradle/libs.versions.toml`.

**This is not a claim of zero non-M3 code.** The app intentionally uses native Android authentication/notifications, generic Compose windows, custom action shells, and procedural artwork. No Compose Material 2 widget imports, AppCompat XML widgets, native `ProgressBar`/`SeekBar`/`SwitchCompat`, or classic circular loading indicators remain in main source.

## Current M3 loading and controls

- `ui/components/EclipseLoadingIndicator.kt` wraps the real M3 Expressive `LoadingIndicator` and owns its experimental opt-in. Every indeterminate screen uses it: instance versions, loader selection, version dialog, market, Microsoft sign-in, Content Manager, and modpack browsing.
- Determinate task/download/splash progress uses current lambda-based M3 linear indicators with real values. Unknown work remains indeterminate; there are no invented percentages.
- Switches, checkboxes, radio buttons, and sliders use M3 components with whole-row semantics where required. Slider state preserves live input and release completion.
- Menus use `ExposedDropdownMenuBox`, anchored fields, and M3 menu items. Dialogs use M3 surfaces/content even when their window is a generic Compose `Dialog`.
- Confirmed directional icons use AutoMirrored variants.

## Themes and contrast

`System default` chooses Urban dark or Light from system night mode. Explicit `Urban` is always dark; explicit `Light` is always light. Both schemes define all M3 surface container, inverse, and fixed roles rather than leaving stock components with unrelated defaults.

JVM tests cover the container/on-container pairs. Custom account tiles choose black or white initials by actual contrast, and task-status dots use readable semantic roles. Loader PNGs and skin/cape artwork are not recolored as UI chrome.

## Intentional native or custom elements

| Element | Why it remains |
|---|---|
| Native Android `WebView` in Microsoft sign-in | Authentication surface, not an M3 component |
| Native text `Toast` notifications | Existing platform feedback; not mislabeled as M3 Snackbars |
| Platform window theme | Android launch chrome only; startup content is one Compose-only crescent and M3 progress phase, with no AndroidX SplashScreen phase |
| Generic Compose `Dialog` containers | Current window API with M3 content; the container itself is not an M3 widget |
| Hand-built Content Manager segmented buttons and Home action shells | Intentional custom controls, preserved for behavior/layout |
| Mod-loader PNGs and imported instance bitmaps | Brand/user artwork, not loading spinners or generic icons |
| Skin heads, capes, 3D player, emote drawings, theme reveal | Procedural rendering and motion, not stock M3 components |

Unused emote placeholder vectors were removed. Active emote artwork is drawn by SkinWalker.

## Resolved deprecations

- Linear progress uses the lambda overload rather than the deprecated Float overload.
- Slider input uses `SliderState`.
- Confirmed directional icons use AutoMirrored properties.
- Compose tests use the existing rule APIs with explicit synchronization. The v2 harness migration is deferred to dedicated work that accounts for continuous animations.

## Scope

This is a source/resource audit, not a screenshot or device-performance claim. Native Toasts, generic dialog containers, hand-built clickable shells, and brand artwork were not migrated merely to make a table look virtuous. `docs/ICON_AUDIT.md` records icon provenance.
