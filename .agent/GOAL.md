# Goal

Implement a coherent, purposeful Material 3 motion system throughout EclipseLauncher on the `motion-library` branch, never on `main`. Motion must clarify navigation, state, hierarchy, feedback, and direct manipulation while preserving layout and product behavior.

## IN SCOPE
- A small app-local motion foundation using the real resolved Material 3 `MotionScheme` and Compose APIs.
- Role-based specs, app/subtree/per-call overrides, system reduced-motion handling, cancellation-safe animations, and controlled-clock tests.
- Motion-only batches for shared feedback, navigation, dialogs/disclosure, meaningful list/state changes, and justified gestures.
- A final audit for raw ad-hoc animation specs, reduced motion, disposal, and CI/APK evidence.
- Correct speculative motion notes as their corresponding APIs are migrated.

## OUT OF SCOPE
- A separate library repository or new dependency.
- Sensor parallax, Lottie/Rive, screenshots, or claims about the user's phone.
- Layout, feature, navigation-structure, data, signing, or unrelated bug-fix changes.
- Local Gradle builds/tests. All verification runs in GitHub Actions through `gh`.
- Expensive continuous decoration or motion that obscures content, blocks actions, or ignores reduced-motion settings.

## 2026-12-09 expansion
- Cover every default Material/raw clickable with press and hold-to-hover feedback through the shared indication system.
- Add mobile long-press hover visuals, success toast/check animations, and crossfades for settings/tab state.
- Audit and report exact existing and newly used icon sources.

## 2026-12-10 phone-feedback continuation
- Fix segmented-indicator continuity without weakening tap/swipe/bounds regression coverage.
- Verify the stronger press/hold feedback in CI.
- Document the verified SkinWalker cape path; do not implement cape rendering without a separately scoped decision.

## 2026-12-10 new approved scope (supersedes the cape-only-audit limitation)
- Restore only Content Manager tab-button behavior from `origin/main`; do not roll back other motion work.
- Add local-account Pick/Clear Cape controls and render stored/Microsoft capes behind the player with correct geometry, UVs, posing, and lifecycle.
- Research Zalith Launcher 2 and Xiaomi motion approaches; apply only purposeful, performant techniques compatible with the existing app-local motion system.
- Add a clean, fast Android splash experience without an artificial loading delay.
- Replace the theme change with a polished 750 ms terraform-inspired transition, with reduced-motion behavior and controlled-clock tests.

### New OUT OF SCOPE
- Rolling back unrelated screens, shared motion, accessibility, or feedback.
- Copying GPL implementation code, adding decorative continuous work, promising literal zero dropped frames, screenshots, or local Gradle execution.
- Artificial splash delays or blocking startup on network/data work.

## 2026-12-11 follow-up scope (new user instructions supersede earlier duration constraints)
- Replace Content Manager auto-switch-to-installed behavior with a cumulative new-download badge on Installed; clear it when Installed is tapped.
- Match Pick Cape styling to Pick Skin and verify/report all accepted legacy/HD cape dimensions and rendering rules.
- Use a 450 ms splash exit with a real Material 3 determinate progress indicator beneath the crescent; the requested duration now overrides the earlier no-delay preference.
- Slow the theme reveal from 750 ms to 1000 ms, add more deterministic square particles and obvious transformation overlays at the top of the app content layer.
- Restore system bars correctly after fullscreen/back/dispose and audit other system-bar hiding paths.
- Produce a sourced M3 element audit covering icons, indicators, toggles, sliders, deprecated overloads, and custom/native elements.

### New OUT OF SCOPE
- System-window overlay permissions or claiming to animate above Android system bars.
- Unrelated M3 rewrites unless required by these six items; the audit reports rather than automatically migrates other components.
- Local Gradle, screenshots, phone-performance claims, or test-count reporting.

## 2026-12-12 preservation and confirmed follow-up scope
- Preserve all current local work on `wip/system-bars`; do not merge red work or change `main`.
- Centralize system-bar policy and controller with reapplication on resume/focus/config/dialog/dispose; use fake-controller tests, max 2 CI runs, then move on if red.
- Trace and fix Dynamic Material You refresh/fallback using dynamic APIs, configuration changes, debug-only accent diagnostics, and WallpaperManager fallback only if system accents do not update.
- First inventory, then migrate only loading indicators, progress bars, toggles, and sliders in separate CI batches. Keep mod-loader brand PNGs and unconfirmed native/generic/custom shells untouched.
- Migrate only the confirmed directional icons to AutoMirrored variants.

## 2026-12-12 follow-up scope
- Replace the two-stage native+Compose splash with one immediate Compose-only 450 ms crescent/progress exit; no artificial delay or replay on rotation/background return.
- Audit and eliminate idle/back blank frames without hiding unresolved navigation behavior behind delays; add idle-back regression coverage.
- Use loader icons instead of first-letter fallback in the instance switcher while preserving real custom instance bitmaps.
- Remove Dynamic/Material You from runtime options and diagnostics; provide System Default, Light, and Urban with legacy-setting migration.
- Show `Downloaded <content title>` with deterministic long-name truncation instead of `Installed to <instance>`.
- Preserve system bars, badges, cape rendering, M3 controls, and CI-only verification.

## 2026-12-12 theme, branch, and full-cleanup goal
This section supersedes the earlier instruction to keep `main` unchanged. Deliver a coherent two-theme application and a sincerely audited, maintainable project from a new `wsp` branch after safely consolidating the existing green work into `main`.

### IN SCOPE
- Merge the green `wip/system-bars` work into `main`, verify `main` through GitHub Actions, remove the other Git branches only after explicit confirmation of exactly which branches, then create and use `wsp`.
- Make Urban the fixed dark theme and Light the fixed light theme. System default must select Urban in system dark mode and Light in system light mode.
- Redesign Light as an intentional Material 3 palette with coherent brand, surface, container, outline, and foreground roles rather than a color inversion.
- Audit dialogs, menus, spinners, loading states, and all other UI color pairings for invisible/low-contrast content; correct the actual semantic color causes and add focused tests.
- Find every loading/progress implementation, specifically instance-creation Minecraft-version and mod-loader loading, and replace remaining non-M3 indicators while preserving mod-loader brand artwork and real loading state.
- Review every tracked source/config/resource/documentation file, including all Kotlin/Java lines, for unused imports, untidiness, proven dead or duplicate code, inconsistent naming, misplaced environment configuration, error handling, state ownership, and reusable component boundaries.
- Organize folders/packages and modularize only where the audit supports it; use small behavior-preserving batches with regression coverage rather than a big-bang rewrite.
- Add concise, useful, lightly humorous documentation; no verbose joke essays.
- Verify every integrated batch through GitHub Actions with `gh`; keep a final green CI and debug APK.

### OUT OF SCOPE
- Deleting project files or branches merely to satisfy an ambiguous phrase; destructive branch removal requires confirmation of the exact refs.
- Committing `.agent/`, unrelated untracked `.agent/icons-task/` or `.icon-work/`, secrets, tokens, local machine configuration, screenshots, emulator work, local Gradle execution, test-count reporting, or claims about the user's phone.
- Blanket `catch`/`runCatching` error suppression, arbitrary renames, cosmetic churn without a naming/structure rule, speculative dependency upgrades, or deleting code without reference/generated-entry-point/DI/reflection evidence.
- Migrating native Toasts, generic Dialog containers, hand-built clickable shells, or replacing mod-loader brand icons unless required for a specifically reported contrast/loading defect; prior behavior and feature guarantees remain unless this request changes them.
- Artificial delays, fake progress, reduced-motion regressions, or weakening tests to obtain green CI.

## 2026-12-13 UX/motion principles pass
Apply the user's animation principles as one coherent shared-component pass on `wsp`, preserving the last green test harness and all existing product behavior.

### IN SCOPE
- Success feedback users can perceive: a brief pulse, optional haptic, and finite particles for existing success confirmations.
- Continuity: expand existing elements rather than replacing them, natural skeleton-to-content and last-item-to-empty-state transitions.
- Vector-icon morphs using a short crossfade/blur where the platform supports it, with reduced-motion and compatibility fallbacks; preserve brand bitmaps.
- One reusable edge-resistance/rubber-band behavior for real list boundaries, including release settling and reduced-motion handling.
- Focus staging through existing scrims/dimming, and an audit of touch targets, choice count, timing, familiar navigation, and progress semantics.
- Controlled-clock and pure state tests through GitHub Actions only; document which principles are intentionally satisfied by existing layout/rendering rather than new animation.

### OUT OF SCOPE
- Animating every control, decorative infinite effects, fake loading progress, delaying actions, hiding state behind animation, or changing the existing 3D renderer/draw order.
- Generic Dialog/native Toast migrations, brand icon recoloring, dependency upgrades, screenshots, emulator work, local Gradle, test-count reporting, or claims about the user's phone.
- Reopening the Compose v2 harness migration or changing `main`; all new work stays on `wsp`.
