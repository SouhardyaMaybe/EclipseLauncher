# Plan

- [x] 1. Read `docs/ICON_AUDIT.md`; read the real icon call sites.
- [x] 2. Reconcile audit vs. code; build the deduplicated concept list.
- [x] 3. Write `icon-style.json` (our own style, not Material's).
- [x] 4. Hand-draw all icons into `icons.json`, in batches, validating each batch.
- [x] 5. Visual QA: rasterize to PNG, inspect, fix geometry that reads wrong.
- [x] 6. Build the package; write Android VectorDrawable XMLs.
- [x] 7. Deliver to `/storage/emulated/0/Documents/eclipse-launcher-icons/`.
- [x] 8. Final check against GOAL.md; write README + concept list into the delivery.

## Status log
- Steps 1-2 done: audit read, 78 Material symbol names in use, list reconciled.
- Step 3 done: style `eclipse-chamfer` written (24 grid, 2.4 stroke, round caps,
  45-degree chamfered container corners — the signature that makes it not-Material).
- Step 4 done: 75 icons hand-drawn in `.icon-work/draw.py` -> `.icon-work/icons.json`.
  `validate.py` reports OK: 75 icons, 0 errors, 0 warnings.
- Step 5 done: full-set contact sheets rendered at 16/72/84/150/170/200 px in light and
  dark and inspected; 14 icons redrawn until each reads correctly.
- Step 6 done: SVG package built (`svg/`, `sprite.svg`, `icons.css`, `manifest.json`,
  `catalog.html`, `README.md`, `package.json`) plus 75 Android VectorDrawables
  generated from the same `icons.json` by `.icon-work/vector.py`.
- Step 7 done: delivery assembled by `.icon-work/deliver.py` at
  `/storage/emulated/0/Documents/eclipse-launcher-icons/` (75 SVG + 75 XML, 1.3 MB).
- Step 8 done: `validate.py --built <delivery>` → OK, 75 icons, 0 errors, 0 warnings;
  all 75 VectorDrawables re-parsed as valid XML; 75 symbols / 75 rows in the catalog;
  light and dark preview sheets inspected.
