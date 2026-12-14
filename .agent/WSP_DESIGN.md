# WSP design decisions

## Theme contract
- `LIGHT` always resolves to the warm-neutral Eclipse light scheme.
- `URBAN` always resolves to the existing Urban ash dark scheme; system night mode cannot change an explicit selection.
- `SYSTEM_DEFAULT` is only a selector: Urban dark for system night mode, Eclipse light otherwise.
- Remove the unused Eclipse blue dark scheme and the duplicate Urban light name. Light reuses the existing warm-neutral Urban counterpart with a clearer name, not an inverted dark palette.
- Define every M3 surface container, inverse, and fixed role explicitly. Stock dialogs/menus should not inherit unrelated default fixed/surface colors.
- Verify text-role pairs at WCAG AA 4.5:1 or better in pure JVM tests. Decorative status dots and loader artwork are audited separately; a dot is not text, but still must remain visible against its surface.

## Loading contract
- Use one app wrapper around the real M3 Expressive `LoadingIndicator` for indeterminate work. The wrapper owns the experimental opt-in so screens do not leak it.
- Preserve determinate linear/circular progress and its real values. Do not turn unknown progress into a fake percentage.
- Preserve loader brand PNGs, splash branding, and skeleton layout; brand artwork is not a spinner.
- Verify indicator visibility/semantics through real state and keep a source inventory for all classic indeterminate circles.

## Cleanup approach
- Establish a tracked-file review ledger before structural edits.
- Make no deletion without reference and entry-point evidence (including Hilt, Room, Android resources, reflection, and generated code).
- Use explicit state holders and typed boundary errors where the existing code proves a need; no blanket catches or architecture astronaut cosplay.
- Keep documentation short, useful, and occasionally amused. The code still does the talking.
