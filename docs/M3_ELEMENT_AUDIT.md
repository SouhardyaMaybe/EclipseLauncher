# Material 3 element audit

## Basis and verdict

Resolved UI stack: `androidx.compose.material3:material3:1.5.0-beta02` (`gradle/libs.versions.toml:15,52`). Material Icons come from `androidx.compose.material:material-icons-extended`; that is an icon library, not Material 2 UI widgets.

**Zero-non-M3 proof: NO.** The app has no Compose Material2, AppCompat, Material Components XML widgets, native `ProgressBar`/`SeekBar`/`SwitchCompat`, or XML widget layouts found in this audit. It nevertheless uses native Android UI, generic Compose containers, custom control shells, and deprecated M3/icon APIs. Intentional custom artwork is listed separately rather than mislabeled as a legacy component.

## A — Native/generic UI and hand-built controls (not M3 components)

| Element | Evidence | Assessment |
|---|---|---|
| Native Android WebView | `ui/screens/MicrosoftAuthScreen.kt:229` creates `WebView`; `:244` hosts it with `AndroidView` | Native authentication surface, not an M3 component |
| Native text Toasts | Examples: `ui/EclipseApp.kt:147,212`, `ui/screens/SettingsScreen.kt:438,487,637,645,788,807`, `ui/screens/ContentManagerScreen.kt:965,977,988,996,1013`, `ui/components/SkinCustomizationDialog.kt:133,147` | Platform notifications, not M3 Snackbars |
| Platform splash/window theme | `MainActivity.kt:23` installs native SplashScreen; `res/values/themes.xml:3` uses `android:Theme.Material.NoActionBar` and `:7` uses `Theme.SplashScreen` | Platform launch chrome. The in-splash `EclipseSplash.kt:44` indicator itself is current M3 |
| Generic Compose Dialog containers | `ui/components/VersionSelectorDialog.kt:65`, `ui/components/SkinCustomizationDialog.kt:157`, `ui/screens/UtilsScreen.kt:328,513`, `ui/screens/ModpackBrowserScreen.kt:322` | Current Compose window API, but not an M3 dialog component. Their M3 Surface/content does not change the container type |
| Hand-built segmented control | `ui/screens/ContentManagerScreen.kt:236` builds Installed/Browse from `Row`, `Box`, `clickable`, and backgrounds | Intentional custom control, not M3 `SingleChoiceSegmentedButtonRow` |
| Hand-built action shells | `ui/screens/HomeScreen.kt:352-356` nametag caret, `:423-445` empty-instance action, `:722-752` Play action | Custom clickable surfaces, not M3 Button variants |

## B — Deprecated APIs resolved in this follow-up

| API | Current implementation |
|---|---|
| `LinearProgressIndicator(progress: Float)` | Migrated to the lambda overload in `ui/screens/ModpackBrowserScreen.kt:510-516` (`RealDownloadProgress`), preserving real progress, width, colors, and numeric text |
| `Slider(value: Float, ...)` | Migrated to `SliderState` in `ui/components/Preferences.kt:190-199,218-225`, preserving live values, ranges, steps, callbacks, and release completion |
| `Icons.Filled.ArrowBack` | Replaced with `Icons.AutoMirrored.Filled.ArrowBack` in Modpack Browser and Content Manager |
| `Icons.Filled.ListAlt` | Replaced with the AutoMirrored equivalent in Home |
| `Icons.Filled.Article` | Replaced with the AutoMirrored equivalent in Home and Utils |
| `Icons.Filled.RotateRight` | Replaced with the AutoMirrored equivalent in Settings |

These were M3 components or icon properties whose signatures/properties were deprecated in the resolved stack; the confirmed migrations are complete. No other unscheduled M3 migration is implied.

## C — Current M3 already in use

- **Loading/progress:** `CircularProgressIndicator` in `VersionSelectorDialog.kt:106`, `CreateInstanceScreen.kt:192`, `MarketScreen.kt:153`, `MicrosoftAuthScreen.kt:161`, and `LoaderPickerScreen.kt:177`; expressive `LoadingIndicator` in `ContentManagerScreen.kt:888` and `ModpackBrowserScreen.kt:373,820`; lambda-based linear progress in `TasksDialog.kt:228`, `ContentManagerScreen.kt:1727,2140`, and `EclipseSplash.kt:44`.
- **Selection controls:** M3 `Switch` in `Preferences.kt:158`, `ContentManagerScreen.kt:469`, and `InstanceEditorScreen.kt:451`; M3 `Checkbox` in `ContentManagerScreen.kt:1920`; M3 `RadioButton` in `Preferences.kt:263`, `AccountSwitcherDialog.kt:130`, `SettingsScreen.kt:300`, and `ModpackBrowserScreen.kt:194`.
- **Menus/chips/dialog content:** current `FilterChip`, `ExposedDropdownMenuBox`, `menuAnchor(PrimaryNotEditable)`, `ExposedDropdownMenu`, `DropdownMenuItem`, `BasicAlertDialog`, and standard title/text/button `AlertDialog` usage.

## D — Intentional custom visual content (not expected from M3)

| Visual | Evidence |
|---|---|
| Loader branding | `ui/components/LoaderIcon.kt:27-40`: bundled grassblock/Fabric/Forge/NeoForge/OptiFine/Quilt PNGs rendered with Foundation `Image`. These are brand assets, not M3 icons |
| Instance bitmaps and initial tiles | `ui/components/Ui.kt:81-95,124-131`: generated initial/fallback tile and imported bitmap artwork |
| Remote project artwork | Coil `AsyncImage` in `ContentManagerScreen.kt:413`, `MarketScreen.kt:272`, and `ModpackBrowserScreen.kt:537,1048` |
| Skin heads/procedural bitmap/3D model | `ui/character/SkinHeadFace.kt:57-90`, `ui/character/DefaultSkin.kt:26-49,68-69`, and `skinwalker/.../PlayerModel3DKt.kt:157-187,234-289` |
| Emote/pixel/vector artwork | `skinwalker/.../EmotePoseIcon.kt:115-130`; local painter resources in `SkinCustomizationDialog.kt:419-432,506-513` |
| Motion/status drawing | `ui/motion/MotionFeedback.kt:99-134` success check, `ui/components/TasksDialog.kt:263-281` status dot, `ui/motion/LivelyInteraction.kt:319-343` interaction effects, and `ui/theme/TerraformThemeTransition.kt:91-125` theme reveal |

No active Unicode/emoji symbol was found being used as a substitute icon. Punctuation such as `·`, `•`, and `…` is text content. Bundled `ic_emote_*.xml` and `ic_emoji_24.xml` resources had no current main-source rendering reference at audit time.

## Scope of this report

This is a static source/resource audit, not a device-rendering or zero-deprecation proof. It identifies what is native, custom, deprecated, and current M3 without automatically migrating unrelated screens. `docs/ICON_AUDIT.md` documents icon provenance; it is not a zero-non-M3 proof.
