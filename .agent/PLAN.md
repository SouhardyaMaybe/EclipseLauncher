# Motion implementation plan

- [x] Create the `motion-library` branch and inventory the approved design/map.
- [x] Review the failed implementation and identify the incorrect APIs and process violations.
- [x] M1 verified foundation: real Material specs, roles, overrides, reduced motion, press/disclosure primitives, controlled-clock tests. CI 48053838871 green; APK artifact 16164212147.
- [x] M2 shared feedback: theme, primary controls, emote expansion. CI 48079360201 green; APK artifact 16176279237.
- [x] M3 navigation and overlays: directional transitions, tasks/account dialogs, disclosure. CI 48120281586 green; APK artifact 16194599464.
- [x] M4 lists and state changes: keyed instance/account motion and task status color. CI 48132101004 green; APK artifact 16200636311.
- [x] M5 direct manipulation: segmented-control drag, cancellation, velocity/bounds, tap alternatives. CI 48235652451 green; APK artifact 16251359451.
- [x] M6 final motion audit: raw-spec CI gate, corrected notes, `docs/MOTION.md`, accessibility/performance review. CI 48252077705 green; APK artifact 16259441666.

- [x] M7a interaction-wide feedback: shared lively indication, mobile hold-to-hover, focus/hover, controlled-clock tests. CI 48299141816 green; APK artifact 16282062279.
- [x] M7b success and state motion: success toast/check, settings/tab crossfades, controlled-clock tests. CI 48346039847 green; APK artifact 16305788216.
- [x] M7c final expanded audit and exact icon-source report. CI 48350305479 green; APK artifact 16306474154; `docs/ICON_AUDIT.md` complete.

- [x] M8a fix Content Manager tab indicator continuity: independent selected/drag positions, constraints sizing, one gesture state, and post-offset semantics/bounds. CI 48531774792 green with tap/swipe/bounds assertions intact.
- [x] M8b stronger press/hold feedback: press scale 0.94, bloom alpha 0.22, highlight fill 0.14, border alpha 0.70; CI 48531774792 green. Phone-perceived visibility remains for user verification.
- [x] M8c SkinWalker cape audit: download/storage/decode support exists, but no cape bitmap reaches the renderer and no cape geometry/render path exists. No motion-only fix is justified; rendering requires a separately scoped feature.

## Current phase
M8 complete. Final report uses green CI 48531774792 and debug APK artifact 16400285586; M1-M7c remain complete.

## 2026-12-10 follow-up plan
- [x] R1 restored `origin/main` Content Manager buttons exactly; no other rollback. CI 48544409568 green; APK artifact pending final integrated build.
- [x] R2 cape controls/rendering complete: body-attached six-face geometry, exact UVs, separate texture, legacy/HD handling, async loading and tests. CI 48723786716 green.
- [x] R3 researched ZL2/Xiaomi and applied centralized physics, draw-phase work, cached geometry, finite animations, and reusable renderer buffers without claiming zero dropped frames.
- [x] R4 native crescent splash complete with no artificial delay, reduced-motion exit and API 26/31 configuration tests. CI 48724353922 green.
- [x] R5 exact 750 ms circular old/new theme reveal, deterministic square edge, pure scheme/math tests, real Store/Flow wiring and scale-0 behavior. Full CI 48749882150 green.
- [x] R6 final scope/performance/accessibility audit complete. Full CI 48749882150 and debug APK artifact 16503305908; `main` unchanged and no source changes uncommitted.

## 2026-12-11 six-item follow-up
- [x] F1 cumulative download badge and Installed-tap clearing implemented and tested.
- [x] F2 Pick Cape primary styling and legacy/HD validation verified.
- [x] F3 450 ms M3-progress splash implemented with reduced-motion handling.
- [x] F4 1000 ms layered theme reveal with more particles and top-content overlays implemented and tested.
- [x] F5 system-bar ownership centralized with lifecycle reapplication and fake-controller regression coverage.
- [x] F6 M3/native/custom/deprecated element inventory documented without unrelated migrations.
- [x] F7 final full CI audit and debug APK complete: CI 48959779220, artifact 16610583327.

## 2026-12-12 preservation and follow-up plan
- [x] P0 preserved and pushed all current local work on `wip/system-bars` at `e0c6a77` (unrelated icon-work directories excluded).
- [x] P1 centralized system-bar owner/controller and lifecycle tests complete; CI 48934262528 green on the second allowed run.
- [x] P2 Dynamic theme trace/refresh/fallback complete, add configuration/wallpaper-aware color resolution and debug-only accent values with pure fallback tests.
- [x] P3 write `.agent/analysis/M3_SCOPE_INVENTORY.md` with every loading/progress/toggle/slider site and intentional exception.
- [x] P4 loading indicators verified as M3 with real visibility/source contracts; CI 48942342919 green; brand logos untouched.
- [x] P5 progress indicators use current lambda APIs and real range-info coverage; CI 48949141467 green.
- [x] P6 whole-row M3 toggle semantics and single callbacks verified; CI 48950011457 green.
- [x] P7 SliderState live/release behavior and AutoMirrored icons complete; CI 48955456159 green.
- [x] P8 final full CI 48959779220 green; debug APK artifact 16610583327; claims/evidence and exact phone steps ready.

## 2026-12-12 follow-up plan
- [x] Q1 native logo-only phase removed; one immediate Compose-only 450 ms exit with lifecycle completion and config tests.
- [x] Q2 idle-back regression added and nonblank intermediate/final content verified; unnecessary Dynamic refresh path removed.
- [x] Q3 loader-brand fallback replaces letter tile while preserving custom bitmap decode and source contract.
- [x] Q4 Dynamic runtime/diagnostics removed; legacy migration and System Default/Light/Urban tests complete.
- [x] Q5 Downloaded content-title toast with word-aware truncation tests complete.
- [x] Q6 full CI 48993257339 green; APK artifact 16625135783 and claims/phone steps ready.

## 2026-12-12 WSP consolidation and full-cleanup plan
- [x] W0 user explicitly approved fast-forwarding main, deleting local/remote `motion-library` and `wip/system-bars` after green CI, creating `wsp`, and executing the complete phased cleanup.
- [x] W1 fast-forwarded `main` from `a4c6eadd` to green `84c49194`; full main CI 49000982192 passed including release AAB.
- [x] W2 deleted exactly local/remote `motion-library` and `wip/system-bars`; created and pushed `wsp` from green main. Only `main` and `wsp` remain; `wsp` is checked out.
- [x] W3 theme contract and intentional neutral Light palette complete with full M3 roles; CI 49006134669 green. Custom account-tile/status-dot contrast repairs and regressions green in CI 49007608916. Stock dialogs/menus use the corrected semantic roles; brand/artwork colors preserved.
- [x] W4 shared M3 Expressive loader now covers every indeterminate screen, including both reported instance-creation paths; semantics/visibility and whole-source contracts pass in green CI 49009091255. Determinate progress and loader branding preserved.
- [x] W5 complete 246-file ledger and whole-tree static line/resource audit; XML validity, imports, resources, duplicates, errors, state, config and architecture reviewed. Evidence and target conventions are in `.agent/analysis/`; no binary was claimed as line-read and no deletion is based on filename alone.
- [x] W6 cleanup complete in small verified batches: unused imports/warnings, proven dead resources/reference tree, shared loading component, startup/cancellation/storage/network boundaries, public BuildConfig environment, focused state holders, account refresh outcomes, and the accidental-file cleanup. The v2 harness migration was rejected and rolled back to the last green test environment instead of forcing it.
- [x] W7 README, ARCHITECTURE, CONFIGURATION, MOTION, M3 and icon documentation now describe the actual modules, state/error ownership, two themes, environment precedence, M3/native exceptions, and CI-only verification with concise humor.
- [x] W8 final CI 49095076110 GREEN at `e0dbbdd`; debug APK artifact available. Final scope/branch check complete: production cleanup and docs retained, accidental agent/icon files removed, v2 harness migration rolled back to the proven green environment, main unchanged, phone visuals not claimed.

## 2026-12-13 UX/motion principles plan (completed)
- [x] UX1 finite success pulse/check, deterministic particles, default confirmation haptic with `hapticEnabled` opt-out, readable reduced-motion feedback, auto-dismiss/disposal coverage; final CI green.
- [x] UX2 shared vector-icon crossfade/blur morph with API 31+ effect, pure compatibility-policy and controlled-clock reduced-motion tests, applied only to the fullscreen vector icon; brand bitmaps untouched.
- [x] UX3 crossfade CreateInstance skeleton/error/content and Home last-instance/empty state without losing selection identity; CI 49121660582 green, including nullable outgoing-state regression coverage.
- [x] UX4 one reusable rubber-band modifier handles both list edges, reverse relaxation, bounded resistance, release settling, reduced motion, and disposal; applied to instance/version lists with platform overscroll disabled locally. CI 49130540145 green.
- [x] UX5 completed the UX audit: 48dp header/caret targets have merged-bounds tests, familiar layouts and real progress remain, existing dialog scrims own focus, and `docs/MOTION.md` records all requested principles and deliberate non-goals without changing the 3D renderer.
- [x] UX6 final integrated GitHub Actions CI 49136345149 GREEN at `543e998`; debug APK artifact 16685990662. `origin/wsp` matches HEAD, `origin/main` remains `84c49194`, `.agent` notes stay local, and phone appearance/smoothness remains unverified.
