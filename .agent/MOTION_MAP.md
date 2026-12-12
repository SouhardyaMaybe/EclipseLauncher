# Motion map — implemented on `motion-library`

See `docs/MOTION.md` for the normative guide and non-goals.

| Area | Implemented motion | Deliberately still |
|---|---|---|
| Theme | `THEME` role preserves the 350 ms color-scheme interpolation and content identity | Typography, shapes, static palette |
| Home | Press feedback on empty-instance and Play; caret disclosure; keyed instance rows | Header icons, nametag typography |
| Preferences | Shared large-row press feedback; stock M3 controls | Switch/radio/checkbox internals |
| Navigation | Forward right cover, back left restore, predictive-back spec | No shared elements without real continuity |
| Tasks/account dialogs | Dialog role, accordion details, keyed account rows, status-color interpolation | Real progress values |
| Create/loader/modpack | Role-based filter/icon and accordion disclosure | Version cards keep their existing single entrance; no duplicate stagger |
| Content Manager | Accordion disclosure and direct segmented-control drag with tap alternatives | Search, forms, real network state |
| Skin customization | Expand-role emote-picker sizing | Direct 3D manipulation and renderer behavior |
| Reduced motion | Snap finite transitions; direct input remains direct, release snaps | Semantic text/icon state remains available |

Tests cover controlled-clock resolution, overrides, reversal, reduced motion, disposal, navigation continuity, keyed-list placement, accordion lifecycle, and drag/cancel/release behavior. CI additionally runs `:app:checkMotionSpecs`.
