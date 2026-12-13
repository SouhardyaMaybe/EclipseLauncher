# EclipseLauncher icon set — `eclipse-chamfer`

75 original icons for EclipseLauncher, drawn by hand for this project.
Nothing here is copied from Material Design Icons (or any other icon library):
the shapes, the construction and the colour system are our own.

- **Grid** 24 × 24, **live area** 20 × 20 — the same box Material's icons occupy,
  so the app's `Modifier.size(24.dp)` slots keep working.
- **Paint** filled shapes, no outlines.
- **Two tones** — `detail` (full strength) carries the identifying feature,
  `body` (38 %) carries the mass.
- **Signature** every container is a **45° chamfered (cut) rectangle**, never a
  rounded one. That cut corner is what makes the set look like itself.

| File | What it is |
|------|------------|
| `svg/` | One standalone SVG per icon (24 × 24, light palette in hex). |
| `sprite.svg` | All 75 icons as `<symbol>`, painted with CSS variables. |
| `icons.css` | The tone variables per state (default / hover / active / disabled) and theme. |
| `manifest.json` | Name, label, group, tags for every icon. |
| `catalog.html` | Review page: every icon in every state and size, light and dark. Open it in any browser. |
| `preview-light.png`, `preview-dark.png` | Contact sheets of the whole set. |
| `android/drawable/` | One **Android VectorDrawable** per icon (`ic_ecl_<name>.xml`). |
| `android/manifest.json` | Resource name ↔ icon name ↔ file. |
| `CONCEPTS.md` | The deduplicated concept list with the Material symbol each one replaces. |
| `PACKAGE.md` | The generated SVG package's own readme (CSS variables, states, dark mode). |

## The concept list

`docs/ICON_AUDIT.md` listed 78 distinct Material symbol names, but the app uses most of
them for the same job (`Filled.Create` and `Outlined.Edit` are both "edit"; `Filled.Games`
and `Filled.SportsEsports` are both "gamepad"; `Filled.ChevronRight` and
`AutoMirrored.Filled.KeyboardArrowRight` are both "chevron right"). After merging those,
**75 semantic concepts** remain — see `CONCEPTS.md` for the full table with the screen
each concept appears on.

Loader brand marks (Forge / Fabric / NeoForge / Quilt / OptiFine) and the Steve / Alex
skins are third-party raster assets and are deliberately **not** in this set.

## Using the SVGs

```html
<!-- inline, inherits the CSS variables -->
<svg width="24" height="24" aria-hidden="true"><use href="sprite.svg#add"/></svg>

<!-- standalone file, light palette baked in -->
<img src="svg/add.svg" width="24" height="24" alt="Add">
```

Import `icons.css` once to get the exact palette, the four states and dark mode
(`.dark` / `[data-theme="dark"]` / `prefers-color-scheme`):

```css
@import "icons.css";
```

| Theme | detail | body |
|-------|--------|------|
| light | `#424242` | `#CFD8DC` |
| dark | `#BBBBBB` | `#3F3F3F` |
| active | `#1565C0` / `#64B5F6` | `#E3F2FD` / `#153B63` |

Those are the app's own theme colours (`Theme.kt`), so the icons sit at the same tonal
level as the text around them.

## Using the Android VectorDrawables

Copy `android/drawable/*.xml` into `app/src/main/res/drawable/` and use them from Compose:

```kotlin
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource

Icon(
    imageVector = null,                       // not used for a drawable resource
    painter = painterResource(R.drawable.ic_ecl_add),
    contentDescription = null,
    tint = MaterialTheme.colorScheme.onSurfaceVariant,
)
```

Each path is painted **white** and carries the tone as an alpha (`detail` = 1.0,
`body` = 0.38). Compose's `Icon(painter, tint)` replaces the colour channels and keeps
the alpha, so one tint colour gives the whole icon the app's colour while the
detail/body contrast survives. The files are 24 dp with a 24 × 24 viewport, so they drop
straight into the existing `Modifier.size(24.dp)` slots.

`ic_ecl_<name>` — the name mapping is in `android/manifest.json`
(`ic_ecl_chevron_right`, `ic_ecl_folder_zip`, …).

## Regenerating

The drawings live in one place — `EclipseLauncher/.icon-work/draw.py` — and are compiled
to `icons.json`, then to the SVG package and to the VectorDrawables:

```bash
cd EclipseLauncher/.icon-work
python3 draw.py                                                  # geometry -> icons.json
python3 /root/.config/opencode/skills/generate-icons/scripts/validate.py icons.json
python3 /root/.config/opencode/skills/generate-icons/scripts/build.py icons.json --out /tmp/eclipse-icons --framework svg
python3 vector.py icons.json /tmp/eclipse-icons/android          # -> VectorDrawable XML
python3 deliver.py                                               # -> this folder
```
