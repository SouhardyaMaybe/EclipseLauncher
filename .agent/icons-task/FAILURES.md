# Failures

## F1 — `touch` kept reading wrong
- **Error signature:** raster shows a blob, not a tap/touch gesture.
- **Tried:** (a) vertical pill + side arcs; (b) circle + ripple arcs below
  (looked like a person); (c) three concentric rings (looked like a target);
  (d) fingertip capsule over a surface bar with two side ticks.
- **Why it failed:** the Material source is `TouchApp` (a hand tapping), so any
  abstract ring reads as "person"/"target" at 24 px.
- **Result:** (d) reads as "finger pressing a surface" — kept.

## F2 — `package` kept reading as a letter "T"
- **Error signature:** raster shows a T / cross, not a box.
- **Tried:** (a) box + lid band + vertical seam; (b) box + wide top lid; (c) chamfered
  square + lid polygon; (d) octagon-ish lid + seam.
- **Why it failed:** a vertical seam under a horizontal band is literally a T.
- **Result:** body box + overhanging lid + small latch rectangle; no centre seam.

## F3 — `texture` read as a slash, then as blobs
- **Error signature:** diagonal strokes spilling past the swatch.
- **Tried:** (a) 4 diagonal bars crossing the whole square; (b) 3 squares in a grid;
  (c) diagonal bars running past the chamfered corners.
- **Why it failed:** the bars leave the swatch's chamfered corners, so the silhouette
  is no longer a square.
- **Result:** bars kept inside the chamfer (3 short diagonals) — reads as a hatched swatch.

## F4 — `rules` (gavel) read as a blob
- **Error signature:** two overlapping quads merge into an unreadable mass.
- **Tried:** (a) rotated square + handle + base; (b) two overlapping quads; (c) single
  quad + handle.
- **Why it failed:** overlapping same-tone quads have no visible seam.
- **Result:** one rotated quad (the mallet head) + a thick handle bar.

## F5 — `rotate` read as a refresh badge
- **Error signature:** arrow + small square = "sync", not "turn".
- **Tried:** chamfered square inside the arc; tilted square (diamond) inside the arc.
- **Why it failed:** an axis-aligned square next to a circular arrow reads as a badge.
- **Result:** a tilted square (diamond) inside the arc reads as "this object turns".

## F6 — `duplicate` read as one blob
- **Error signature:** back sheet hidden behind the front sheet.
- **Tried:** two chamfered squares; a back chamfered square + a front folded sheet.
- **Why it failed:** identical silhouettes merge.
- **Result:** back square + front *folded-corner* sheet, so the two read apart.

## F7 — `file` / `document` / `article` showed a stray white corner
- **Error signature:** white triangle outside the page outline.
- **Tried:** chamfered page + separate fold triangle (the fold sat outside the chamfer).
- **Why it failed:** the page used the 45° chamfer all round, but the fold triangle
  needs a straight 45° cut in the top-right corner.
- **Result:** page drawn with `doc()` (45° cut corner) + the fold triangle inside it.

## F8 — VectorDrawable geometry drift (investigation, not a bug)
- **Error signature:** `MISMATCH ic_ecl_gauge`, `MISMATCH ic_ecl_storage` in the
  geometry cross-check.
- **Tried:** rasterized both outputs solid black and diffed sample by sample.
- **Why it failed:** they did not actually fail — 161 and 2 differing samples out of
  16,000,000 (max delta 32/255) on antialiased edges, because an SVG `<ellipse>`
  element and an equivalent arc path are tessellated differently.
- **Result:** accepted; no shape drift. Every other icon is byte-identical.

## Tooling note
`aapt2` in `/usr/lib/android-sdk/build-tools` is an x86-64 ELF binary and cannot run on
this aarch64 host, so the VectorDrawables were not compiled by aapt. Instead they were
parsed back to SVG, rasterized with resvg and compared against the SVG package.
