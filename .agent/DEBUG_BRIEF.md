# Debug brief — system bars after fullscreen exit

## Goal and current state
Fix system bars disappearing after leaving SkinCustomizationDialog fullscreen. Work is on `motion-library`; `main` is untouched. CI-only via `gh`; no local Gradle or phone claims.

Latest run: https://github.com/SouhardyaMaybe/EclipseLauncher/actions/runs/48770807641 (`a467df4`). Lint & Test fails only `SkinCustomizationDialogTest.exitingFullscreenRestoresSystemBars` at the restored-visibility assertion (`SkinCustomizationDialogTest.kt:153`). Hidden-during-fullscreen assertion passes. Download-badge and cape tests pass; assemble-debug succeeds but is not a green handoff.

## Production trace
- `MainActivity.kt` calls `enableEdgeToEdge()`.
- `SkinCustomizationDialog.kt:155-197` is the only source path that hides system bars.
- Fullscreen uses `LocalActivity.current?.window`, hides `WindowInsetsCompat.Type.systemBars()`, and sets `decorFitsSystemWindows=false`.
- Current onDispose posts to the activity decorView, preserves edge-to-edge (`decorFits=false`), calls `WindowInsetsControllerCompat.show(systemBars())`, then `ViewCompat.requestApplyInsets`.

## Attempts and results
1. Original: `LaunchedEffect` hid bars but never restored them. Replaced with `DisposableEffect` and onDispose restore.
2. CI 48765554883: test did not compile because generic `ComposeContentTestRule` has no `.activity`. Switched suite to `createAndroidComposeRule<ComponentActivity>()`. This was a harness receiver fix, not a production fix.
3. CI 48767196738: restore via ContextWrapper lookup failed. Replaced with LocalActivity to avoid restoring a destroyed dialog window.
4. CI 48769002331: immediate LocalActivity restore still failed. Researched and chose teardown/insets dispatch instead of another window lookup.
5. CI 48770807641: posted activity restore after teardown + requestApplyInsets still fails the same assertion. Two different production approaches failed; further edits stopped.

## Best hypothesis (UNVERIFIED)
The Robolectric root-insets value may not model this dialog/activity visibility transition like a device, or it may remain the old immutable hidden insets object even after `show()`/requestApplyInsets. The repeated failure at the same assertion does not prove the current production calls are absent; it proves the chosen measurement still reports hidden bars. No more production rewrites should occur without a different observation method.

## Next approaches after user instruction
1. Add a test-only recording `OnApplyWindowInsetsListener` and a wrapper around the restore controller to observe the actual show call and the insets delivered after dismissal. Include visibility for statusBars/navigationBars separately, posted-task execution, and whether onDispose runs. This distinguishes stale root-insets measurement from missing restoration.
2. If the listener still receives hidden insets, test restoring before `isFullscreen=false` as well as after teardown, without removing the onDispose fallback. This is a real lifecycle change but should only be attempted after the listener evidence.
3. If Robolectric cannot represent visibility, use a narrow instrumentation/device test for this one behavior while keeping a pure lifecycle test for onDispose. Do not claim Robolectric green by deleting the existing hidden/restored assertions or making them unconditional.

## Other pending work (do not treat as green)
- F1 badges and F2 cape style/sizes have passing tests in the latest red run, but no integrated green CI yet.
- F3 450 ms M3-progress splash and F4 1000 ms layered theme changes are local/uncommitted and were not pushed.
- `docs/M3_ELEMENT_AUDIT.md` is written locally. It distinguishes native/generic/custom UI, deprecated M3 progress/slider overloads, deprecated directional icons, current M3, and intentional custom artwork. Zero-non-M3 proof is explicitly NO.

## Constraints
No test-count reporting, screenshots, local Gradle, secrets, or phone claims. Do not delete/weaken the system-bar regression to obtain green. Latest committed source is `a467df4`; remaining F3/F4/audit changes are local.
