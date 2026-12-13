# Wiki — commands, conventions, gotchas

## Where things live
- `EclipseLauncher/.icon-work/draw.py` — **single source of truth** for the geometry.
  Edit here, never in `icons.json`.
- `EclipseLauncher/.icon-work/geom.py` — geometry helpers (`ch`, `doc`, `fold_tri`,
  `ring`, `arc_bar`, `poly`, `bar`, `head`, `sheet`, …).
- `EclipseLauncher/.icon-work/icon-style.json` — the `eclipse-chamfer` style sheet.
- `EclipseLauncher/.icon-work/icons.json` — generated from `draw.py`.
- `EclipseLauncher/.icon-work/vector.py` — `icons.json` → Android VectorDrawable XML.
- `EclipseLauncher/.icon-work/deliver.py` — rebuilds the whole delivery folder.
- Delivery: `/storage/emulated/0/Documents/eclipse-launcher-icons/`.

## Commands
```bash
cd EclipseLauncher/.icon-work
python3 draw.py                                                    # geometry -> icons.json
python3 /root/.config/opencode/skills/generate-icons/scripts/validate.py icons.json
python3 /root/.config/opencode/skills/generate-icons/scripts/validate.py icons.json --built <out>
python3 /root/.config/opencode/skills/generate-icons/scripts/build.py icons.json --out /tmp/eclipse-icons --framework svg
python3 vector.py icons.json /tmp/eclipse-icons/android
python3 deliver.py                                                 # -> /storage/emulated/0/Documents/...
```

## Conventions
- 24 × 24 grid, 20 × 20 live area (coordinates 2 … 22).
- Fill paint only — never `paint: "stroke"`; `bar` shapes are thick rounded strokes
  with `stroke-width` ≥ `minBar` (2.2).
- Two tones: `detail` (full strength, the identifying feature) and `body` (0.38, the mass).
- Containers are chamfered 45° (`ch()`), never rounded. The page shape uses a straight
  45° cut in the top-right corner (`doc()` + `fold_tri()`).
- Icon names are lowercase kebab-case; the Android resource is `ic_ecl_<snake_case>`.
- VectorDrawables are painted white with the tone as alpha so `Icon(painter, tint)`
  keeps the two-tone read.

## Gotchas
- `doc()` returns a **shape dict**, not a path string; `chp()` returns an evenodd
  chamfered frame.
- `aapt2` under `/usr/lib/android-sdk/build-tools` is an x86-64 ELF binary and cannot
  run on this aarch64 host — VectorDrawables cannot be compiled by aapt here. Verify by
  parsing them back to SVG and rasterizing.
- SVG `<ellipse>` and the equivalent arc path tessellate slightly differently, so a
  byte-compare of the two outputs reports tiny antialiasing differences for icons that
  use ellipses (`gauge`, `storage`). That is noise, not drift.
- No browser is available in this environment: catalog QA goes through the PNG route
  (`/tmp/opencode/qa/sheet.py` + `topng.js`).
