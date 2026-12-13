# Goal

Produce an original, hand-drawn icon set for EclipseLauncher: first a deduplicated list of the
icon *concepts* the app actually needs (derived from `docs/ICON_AUDIT.md` and reconciled against
the real Kotlin call sites), then every one of those icons drawn by hand as SVG geometry in a
style of our own design — ignoring Material Design Icons' shapes, weights and construction
completely — and delivered into `/storage/emulated/0/Documents/`.

## IN SCOPE
- Auditing `docs/ICON_AUDIT.md` against actual `Icons.*` usages in `app/src/main/java`.
- A written concept list with the Material source name for each concept, for traceability.
- One original style sheet (`icon-style.json`) + hand-authored `icons.json`.
- SVG output files (one per icon), sprite, CSS, manifest, catalog, README.
- Android VectorDrawable XML equivalents, since the consumer is a Compose app.
- A visual QA pass (render to PNG, inspect, fix) before delivery.

## OUT OF SCOPE
- Editing the app's Kotlin source to swap the icons in (not asked).
- Loader brand PNGs (Forge/Fabric/NeoForge/Quilt/OptiFine/grassblock) and Steve/Alex skins —
  those are third-party/raster marks and stay as files.
- Material Design Icons paths of any kind (explicitly ignored).
- Git history, commits, branches, dependency changes.
