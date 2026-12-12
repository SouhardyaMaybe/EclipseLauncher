# Confirmed M3 replacement inventory

Resolved stack: Material3 `1.5.0-beta02` (`gradle/libs.versions.toml:15,52`). This inventory covers only the four confirmed categories plus AutoMirrored icons. Native Toasts, generic Dialog containers, and hand-built clickable control shells are explicitly out of scope.

## Loading indicators — one CI batch

| Site | Current implementation | M3 replacement / expected visual |
|---|---|---|
| `ui/components/VersionSelectorDialog.kt:106` | Indeterminate M3 `CircularProgressIndicator` | Keep current M3; verify visible while loading and absent when complete. Same size/color |
| `ui/screens/CreateInstanceScreen.kt:192` | Indeterminate M3 `CircularProgressIndicator` | Keep current M3; no visual change |
| `ui/screens/MarketScreen.kt:153` | Indeterminate M3 `CircularProgressIndicator` | Keep current M3; no visual change |
| `ui/screens/MicrosoftAuthScreen.kt:161` | Indeterminate M3 `CircularProgressIndicator` | Keep current M3; no visual change |
| `ui/screens/LoaderPickerScreen.kt:177` | Indeterminate M3 `CircularProgressIndicator` | Keep current M3; no visual change |
| `ui/screens/ContentManagerScreen.kt:888` and `:1775` | M3 Expressive `LoadingIndicator` | Keep current M3; no custom replacement needed. Same 56 dp primary/secondary indicators |
| `ui/screens/ModpackBrowserScreen.kt:373,820` | M3 Expressive `LoadingIndicator` | Keep current M3; no visual change |

**No custom spinner was found outside these M3 components.** `CircularProgressIndicator` remains appropriate for classic indeterminate waits; `LoadingIndicator` remains appropriate for M3 Expressive loading surfaces. No wavy conversion is required by the existing content.

**Keep:** Fabric/Forge/NeoForge/Quilt/OptiFine/grassblock PNG branding in `ui/components/LoaderIcon.kt:27-40`. These are mod-loader logos, not loading indicators.

## Progress bars — one CI batch

| Site | Current implementation | M3 replacement / expected visual |
|---|---|---|
| `ui/screens/ModpackBrowserScreen.kt:579-584` | Deprecated `LinearProgressIndicator(progress = downloadProgress: Float)` | `LinearProgressIndicator(progress = { downloadProgress }, ...)`; same real fraction, numeric text, track and thickness |
| `ui/components/TasksDialog.kt:228-232` | Current lambda determinate indicator driven by task progress | Keep; assert real range info |
| `ui/screens/ContentManagerScreen.kt:1727-1731,2140-2144` | Current lambda determinate indicators | Keep; assert real range info |
| `ui/screens/ContentManagerScreen.kt:1760-1763` | Current indeterminate linear indicator | Keep; assert absent when not loading |
| `ui/components/EclipseSplash.kt:44-50` | Current lambda determinate indicator driven by the 450 ms exit animator | Keep; existing progress semantics test |

No fake progress values will be introduced and no wavy variant is needed. The deprecated Float-overload migration is API-only; the actual downloaded bytes/fraction and labels remain unchanged.

## Toggles — one CI batch

| Site | Current implementation | Required M3/semantics replacement |
|---|---|---|
| `ui/components/Preferences.kt:124-166` (`PreferenceSwitch`) | M3 `Switch`, row `clickable` without role; row and child both invoke callback | Whole row `toggleable(value=checked, role=Role.Switch, onValueChange=onCheckedChange)`; child `Switch(onCheckedChange=null)`. Preserve checked colors and one flip per action |
| `ui/screens/InstanceEditorScreen.kt:434-458` | Row `toggleable(role=Role.Checkbox)` around M3 `Switch`; child has second callback | Use `Role.Switch`; child `onCheckedChange=null`. Preserve sharedData updates |
| `ui/screens/ContentManagerScreen.kt:438-481` (`InstalledContentRow`) | M3 `Switch` in a non-toggleable row | Whole row `toggleable(role=Role.Switch)`; child `onCheckedChange=null`. Update/delete buttons keep their own actions |
| `ui/screens/ContentManagerScreen.kt:732-743` (`FilterOptionRow`) | M3 `RadioButton(onClick=null)` inside role-less `clickable` row | `selectable(selected, enabled=enabled, role=Role.RadioButton, onClick=onClick)`; preserve enabled/detail behavior |
| `ui/screens/ModpackBrowserScreen.kt:187-198` (`FilterOptionRow`) | Same role-less radio row | Same `selectable` correction; preserve callback and enabled state |
| `ui/components/AccountSwitcherDialog.kt:119-130` | Role-less `clickable` account row with M3 RadioButton | `selectable(selected, role=Role.RadioButton)`; preserve direct switch + dismiss |
| `ui/screens/LoaderPickerScreen.kt:449-464` (`LoaderRadioRow`) | Role-less row and RadioButton both use the same callback | `selectable(role=Role.RadioButton)` on row; child `onClick=null` to avoid double callback |
| `ui/screens/ContentManagerScreen.kt:1913-1924` (dependency row) | M3 `Checkbox` and role-less `clickable` row, both invoke toggle | Whole row `toggleable(value=checked, enabled=available, role=Role.Checkbox)`; child `onCheckedChange=null`. Preserve unavailable state |
| `ui/components/Preferences.kt:252-263` (`SingleChoiceDialog`) | Already `selectable(role=Role.RadioButton)` with `RadioButton(onClick=null)` | No change; reference implementation |
| `ui/screens/SettingsScreen.kt:285-300` (theme options) | Already `selectable(role=Role.RadioButton)` with child `onClick=null` | No change |

Expected visuals: existing M3 thumb/track/check/radio shapes and colors stay the same. Changes are larger/consistent row hit targets and correct accessibility roles, not new thumb icons.

## Sliders — one CI batch

| Site | Current implementation | M3 replacement / expected visual |
|---|---|---|
| `ui/components/Preferences.kt:171-218` (`SliderPreference`) | Deprecated `Slider(value: Float, onValueChange=...)` | M3 `SliderState` + `Slider(state=...)`, preserving valueRange, steps=0, labels and step snapping. Summary updates live; existing callback runs live; finished callback runs once on release |

Call sites in `SettingsScreen.kt:390,507,520,530,549,559,587,597,648,705` all pass real setting values and callbacks; they require no behavior rewrite. No `RangeSlider` exists.

Deprecation evidence: the resolved artifact warns that the Float overload is deprecated in favor of `SliderState`, `onValueChange`, and `onValueChangeFinished` (`Preferences.kt:209` in CI compiler output). Public API docs also describe `onValueChangeFinished` as notification after drag/click completion, not as the live-value setter: https://developer.android.com/reference/kotlin/androidx/compose/material3/Slider.composable

Expected visuals: same M3 track/thumb and continuous (steps=0) track. No new icons, steps, ranges, labels, or content descriptions are removed.

## AutoMirrored icons — safe follow-up

- `Icons.Filled.ArrowBack` in `ModpackBrowserScreen.kt:358,734` and `ContentManagerScreen.kt:1115,1642` → `Icons.AutoMirrored.Filled.ArrowBack`.
- `Icons.Filled.ListAlt` in `HomeScreen.kt:175` → AutoMirrored equivalent.
- `Icons.Filled.Article` in `HomeScreen.kt:193` → AutoMirrored equivalent.
- `Icons.Filled.RotateRight` in `SettingsScreen.kt:580` → AutoMirrored equivalent.
- `Icons.Outlined.Article` in `UtilsScreen.kt:198,496` → AutoMirrored equivalent.

Expected visuals: same icons in LTR, correct automatic direction in RTL.

## Intentional exceptions / code-search exclusions

- Mod-loader brand PNGs in `LoaderIcon.kt` and all Coil/project/instance artwork.
- Native WebView/Toasts/platform splash window APIs, generic Compose Dialog containers, and hand-built clickable control shells (explicitly not confirmed for migration).
- Custom success checks, status dots, press blooms, emote drawings, skin/cape/3D rendering, and the Terraform reveal. These are artwork/effects, not loading widgets.
- Existing M3 components already using current APIs are retained rather than rewritten for style alone.

After each category, code search must show no remaining custom widget of that category outside these exceptions. Tests use real wiring: loading appears/disappears, progress carries actual range values, toggles flip once with correct roles, and slider live values/commit-on-release behave as described.
