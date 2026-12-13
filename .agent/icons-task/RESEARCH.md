# Research

## Sources consulted (2026-12-09)

| What | Where | Why |
|------|-------|-----|
| Icon inventory | `docs/ICON_AUDIT.md` (repo) | The audit the user pointed at. |
| Real usage | `app/src/main/java/**` grep for `Icons.` | 78 distinct symbol names in 16 screens/dialogs. |
| Palette, type | `app/src/main/java/.../ui/theme/Theme.kt` (lines 52–125) | Eclipse light/dark `onSurfaceVariant` + `outlineVariant`, brand `#1565C0` / `#64B5F6`, Geist. |
| Android colours | `app/src/main/res/values/colors.xml`, `themes.xml` | Surface `#1C1D1D`, theme `android:Theme.Material.NoActionBar`. |
| SDK levels | `gradle/libs.versions.toml` | `minSdk = 26`, `targetSdk = 34` → VectorDrawable `fillType`/`strokeLineCap` (API 24+) are safe. |
| Icon rendering size | `ContentManagerScreen.kt:455`, `SettingsScreen.kt:173` | `Modifier.size(24.dp)`, `Icon(imageVector, tint = …)`. |
| VectorDrawable XML | https://developer.android.com/develop/ui/views/graphics/vector-drawable-resources | `<vector>` / `<path>` attributes: `pathData`, `fillColor`, `fillAlpha`, `fillType`, `strokeColor`, `strokeWidth`, `strokeAlpha`, `strokeLineCap`, `strokeLineJoin`. |
| Rasterizer | `@resvg/resvg-js` (npm, already installed locally) | Used for the QA contact sheets and the geometry cross-check; no browser available in this environment. |
| Validator | `/root/.config/opencode/skills/generate-icons/scripts/validate.py` | Live-area ±0.06, `minBar`, tone and naming rules. |

## No web research needed for the drawing itself
The whole style is our own; no icon library was consulted for shapes. Material paths were
deliberately not opened.
