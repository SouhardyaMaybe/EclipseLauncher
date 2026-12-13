# Log

## 2026-12-09 — icon set for EclipseLauncher

### Step 1–4 (done earlier)
- Read `docs/ICON_AUDIT.md` + every `Icons.*` call site in `app/src/main/java`.
- 78 distinct Material symbol names → **75 semantic concepts** (3 merges, see CONCEPTS.md).
- Style sheet `.icon-work/icon-style.json` (`eclipse-chamfer`): 24 grid, 20 live area,
  fill paint, 2 tones (detail 1.0 / body 0.38), 45° chamfered container corners.
- All 75 icons hand-drawn in `.icon-work/draw.py` → `.icon-work/icons.json`.
- `validate.py` → `OK: 75 icon(s), 0 error(s), 0 warning(s)`.

### Step 5 — visual QA
QA rig (in `/tmp/opencode/qa`): `sheet.py` renders `icons.json` to a contact-sheet SVG
(at any theme/state/size), `topng.js` rasterizes with resvg, `geomcheck.py` +
`vec2svg.py` compare the VectorDrawable output against the SVG package.

Redrawn after looking at the raster:
- `edit` → real pencil; `cloud-download` → real cloud; `folder-zip` → zipper teeth;
  `touch` → finger over a surface; `rotate` → arc around a tilted square;
  `restore` → clock + counter-clockwise arrow; `package` → lidded box;
  `texture` → diagonal hatch swatch; `duplicate` → two sheets; `file`/`document`/
  `article` → proper folded corner; `rules` → gavel; `cached` → two-arrow cycle.

Dead ends (see FAILURES.md): fingerprint/ripple variants of `touch` read as a person;
stacked-lid variants of `package` read as a "T"; extra polygon on `rules` read as a blob.

Full-set sheets rendered at 72/84/150/170/200 px in **dark and light**, plus a 16 px
sheet: every icon now reads correctly at both sizes and in both themes.

### Step 6 — build + Android
- `build.py icons.json --out /tmp/opencode/eclipse-icons --framework svg` → `svg/`,
  `sprite.svg`, `icons.css`, `manifest.json`, `catalog.html`, `README.md`, `package.json`.
- `validate.py icons.json --built …` → `OK: 75 icon(s), 0 error(s), 0 warning(s)`.
- `.icon-work/vector.py` writes one Android VectorDrawable XML per icon from the
  **same** `icons.json` (`drawable/ic_ecl_<name>.xml`), white paint + tone alpha so
  Compose's `Icon(painter, tint)` keeps the two-tone read.
- Geometry cross-check: rasterize each VectorDrawable (converted back to SVG) and the
  matching package SVG, both solid black → 73/75 byte-identical, 2 differ only by
  curve-flattening noise (`gauge`, `storage`: 161 / 2 differing samples out of 16M,
  max delta 32/255 on antialiased edges). No shape drift.

### Step 7 — delivery
`/storage/emulated/0/Documents/eclipse-launcher-icons/` holds the SVG package, the
Android VectorDrawables, the concept list, a PNG contact sheet and the README.

### Step 8 — final check
- `validate.py icons.json --built <delivery>` → `OK: 75 icon(s), 0 error(s), 0 warning(s)`.
- `sprite.svg` → 75 `<symbol>`; `catalog.html` → 75 symbols + 75 rows; `manifest.json`
  and `android/manifest.json` → 75 icons each, names identical across all four.
- All 75 VectorDrawable XMLs re-parsed with ElementTree: 0 malformed, all 24 × 24
  viewports, every `<path>` has `pathData`.
- `preview-light.png` / `preview-dark.png` inspected — the set reads correctly in both.
- Delivery size 1.3 MB. No app source was modified.
