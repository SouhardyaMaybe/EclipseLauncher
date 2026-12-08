# FAILURES

## 2026-11-13 — `strictly(...)` in app/build.gradle.kts (HEAD 3f67213)
- Error: `e: app/build.gradle.kts:80:9 Unresolved reference: strictly` (repeated).
- Tried: `resolutionStrategy { strictly("group:artifact:version") ... }` plus `failOnVersionConflict()`.
- Why failed: `strictly` is not a `ResolutionStrategy` member; it exists on dependency constraints (`DependencyConstraint.strictly`), so calls at this level don't resolve.
- Result: build script compilation failed before any module build. Abandoned forcing entirely; rely on normal Gradle highest-version conflict resolution and explicit direct dependencies.

## 2026-11-13 — Lint report not fully visible in CI
- Symptom: `Lint found 6 errors`, only first printed; upload step found no `lint-results.html`.
- Cause: AGP writes `lint-results-debug.html`; console only summarizes first failure.
- Resolution: `android { lint { textReport = true } }` prints full report to stdout; CI upload globs corrected to `lint-results*.html` + intermediates text report.

## 2026-11-13 — Port compile pass 1 (run 43410068232, HEAD 7f2dd53)
- Error signatures:
  - `TaskStore.kt:19 Unresolved reference 'serializer'` + `Not enough information to infer type argument for 'T'`.
  - `Motion.kt:168 This is an experimental animation API for Transition`.
  - `SelectField.kt:161 No parameter with name 'shape' found` (also containerColor, tonalElevation).
  - `HomeScreen.kt:610 No parameter with name 'shape' found` (same).
- Tried: copied the reference UI unchanged, assuming its M3 calls were portable.
- Why failed: M3 1.5 added `DropdownMenu` shape/containerColor/tonalElevation; M3 1.2.1 has no such params. `LauncherTask` was a Room entity shape, not `@Serializable`. `Transition.animateFloat` is still experimental in Compose 1.6.1.
- Fix: added `@Serializable` to `LauncherTask`/`TaskStatus`, local `@OptIn(ExperimentalAnimationApi::class)` on `AnimatedDialog`, removed the newer DropdownMenu params and let M3 1.2.1 defaults apply.
- Result: pushed as f97865b; awaiting CI.

## 2026-11-13 — CI run 43451147660: `sdkmanager: command not found`
- Signature: `Setup Android SDK ... line 1: sdkmanager: command not found` (exit 127).
- Tried: assumed `sdkmanager` is on PATH on `ubuntu-latest` (as ZL2's workflow does).
- Why failed: the runner's preinstalled cmdline-tools are not on PATH (Ubuntu 26 image migration), so the bare command and `$ANDROID_HOME` symlink never ran.
- Fix approach: locate `sdkmanager` under `$ANDROID_HOME/cmdline-tools/*/bin`; if absent, download the official cmdline-tools zip; prepend its bin dir to `$GITHUB_PATH`, then install `platforms;android-37.2` + `build-tools;36.0.0`. Evidence: this is the same manual cmdline-tools bootstrap that the repo's previously green CI used, adapted to the new SDK packages.

## 2026-11-13 — CI run 43451709825: `./gradlew` prints the Java usage
- Signature: `Run Lint ... Usage: java [options] <mainclass>` with no Gradle output, exit 1; same on the earlier wrapper run.
- Cause: the tracked `gradlew` had a mangled final eval (`eval set -- <jvm opts>` without re-appending the main class and `$@`), so it exec'd `java` with no main class. The wrapper jar itself was untracked earlier, which masked the script defect.
- Fix: restore the standard Gradle 9.5 `gradlew`/`gradlew.bat` from ZL2 (same wrapper version) and track `gradle-wrapper.jar` (added in `8836229`). Evidence: ZL2 CI builds with these exact wrapper scripts.

## 2026-11-13 — CI run 43452026824: `Unresolved reference 'ExposedDropdownMenu'`
- Signature: `e: .../SelectField.kt:125:9 Unresolved reference 'ExposedDropdownMenu'` (+ cascading composable error at 130).
- Cause: M3 1.5 moved `ExposedDropdownMenu` to a top-level `ExposedDropdownMenuBoxScope` extension; the file only imported the box/anchor/defaults. It resolved as a scope member under M3 1.2.1 without an import.
- Fix: add `import androidx.compose.material3.ExposedDropdownMenu` (verified against M3 1.5.0-beta02 sources).

## 2026-11-13 — CI run 43452605239: 7x `LocalContextGetResourceValueCall` lint errors
- Signature: `Error: Querying resource values using LocalContext.current is not configuration-aware...` at 7 sites (EclipseApp, InstanceEditorScreen x4, ManageContentScreen, MarketScreen).
- Cause: using `context.getString(R.string.xxx)` inside composables instead of `stringResource(R.string.xxx)`.
- Fix: replaced all 7 occurrences with `stringResource()` (Compose's locale/configuration-aware accessor). Evidence: Compose lint rule flags direct `Context.getString` from `LocalContext.current`.

## 2026-11-14 — ManageContentScreen unresolved/private-local errors (runs 43573673663..43576770952)
- Signatures: `EclipseApp.kt: Unresolved reference 'ManageContentScreen'`; `ManageContentScreen.kt: Modifier 'private' is not applicable to 'local function'`; `Named object cannot be local`; then `Conflicting import: imported name 'X' is ambiguous`.
- Root cause: `PaginationPill` was missing its closing brace. The final EOF brace closed it instead, so `ManageContentScreen` was nested *inside* `PaginationPill`. Kotlin reported the nesting as unresolved/local/private errors at the call site. Inlining the screen into `EclipseApp.kt` then duplicated imports and tried to import file-private helpers.
- Detection fix: brace-depth scan showed depth 1 at the `ManageContentScreen` declaration. Also `grep -iE "error:|e: "` matched `Build Date:`, hiding real errors; use `grep -E "e: file"`.
- Fix: close `PaginationPill` before the screen; keep one top-level `@Composable fun ManageContentScreen` in `src/main/java/.../ui/screens`; restore `EclipseApp.kt` from `a622441`; delete the `src/main/kotlin` move and `sourceSets` hack.
- Verified: CI run 43578498959 (HEAD 478b799) — Lint & Test, Assemble Debug APK, Assemble Release AAB all green.

## 2026-11-14 — Phone crash: ContentType cannot be cast to java.util.List (build 478b799)
- Signature: `ClassCastException: ContentType cannot be cast to java.util.List` at `ManageContentScreenKt.CollapsibleFilterPanel$lambda$0(ManageContentScreen.kt:481)`.
- Cause: `ContentType.values()` returns `Array<ContentType>`, but `visibleTypes` was cast with `as List<ContentType>`. Collapsed branch (`listOf`) worked; expanded branch (array) crashed. Compiler only warned "unchecked cast".
- Fix: use `ContentType.entries` (a `List`) and remove the cast.
- Lesson: CI compile+tests cannot catch runtime casts while `app/src/test` is empty.

## 2026-12-08 — Motion CI 48029402829 and 48030646345 (strike 2)
- Error signatures: unresolved `TouchSlop`, nonexistent `MotionScheme.standard.easing`, nonexistent `Spring.DampingRatioMedium`/`HighMedium`, invalid `Dp` offsets, composable calls inside `graphicsLayer`, duplicate `isReducedMotion`, generic `SnapSpec`/`TweenSpec` errors, and invalid test dependencies in the main source set.
- Tried: a broad app-local motion library written before verifying the resolved APIs, followed by another large speculative patch. Local Gradle was also run despite the CI-only rule.
- Why failed: APIs were invented rather than checked against Material3 1.5.0-beta02/Compose 1.12.1; too much unverified code was pushed at once.
- New approaches considered: (1) replace the implementation with a minimal verified core using only documented `MotionScheme` spec methods and actual Compose spring/gesture signatures; (2) continue patching individual compiler errors, rejected because it repeats the same speculative approach; (3) rely only on stock Material components, rejected because it would not provide the requested centralized roles/overrides.
- Chosen: approach 1. Verified official MotionScheme and Spring documentation plus Navigation 3 animation recipe. No further screen migration until the foundation is green.
- Sources: https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme ; https://developer.android.com/reference/kotlin/androidx/compose/animation/core/Spring ; https://developer.android.com/guide/navigation/navigation-3/recipes/animations

## 2026-12-08 — Motion CI 48041047302 (verified core, strike 1)
- Error signature: `MotionComponentsTest.kt:13 Unresolved reference 'assertDoesNotExist'` in test compilation.
- Tried: imported `assertDoesNotExist` as a top-level Compose test function.
- Why failed: it is a member of `SemanticsNodeInteraction`, as existing `HomeScreenUITest` demonstrates; no import is needed.
- Result: remove only the invalid import. This is a new, isolated test-source issue, not a return to speculative motion APIs.

## 2026-12-08 — Motion CI 48042037198 (Compose clock startup)
- Error signatures: reduced press remained `1.0` instead of `0.96`; press/disclosure had not started; reduced content was not displayed; outgoing content remained after a fixed advance.
- Tried: mutate state with `runOnIdle`, immediately call `mainClock.advanceTimeBy`, then assert values or fixed-time completion.
- Why failed: with `autoAdvance = false`, `runOnIdle` does not recompose. The first manually produced frame commits the state change/starts the effect; later frames drive animation. Fixed elapsed-time assertions were made before startup.
- Result: produce the state-change frame explicitly for intermediate values and use `advanceTimeUntil` with actual animation-state/node-presence conditions for completion. No production timing or test expectations were weakened.
- Source: https://developer.android.com/develop/ui/compose/testing/synchronization

## 2026-12-08 — Motion CI 48046454091 (interaction propagation)
- Error signatures: press remained at its initial value at the first intermediate assertion; disclosure had the same startup assertion failure. Reduced motion, visibility, and disposal cases passed.
- Tried: one recomposition frame plus 16 ms before intermediate assertions.
- Why failed: press emission through `MutableInteractionSource` requires another state propagation before the target/effect updates; a fixed frame count still does not prove the animation started.
- Approaches considered: (1) add more fixed frames, rejected as another timing guess; (2) wait for the actual animated value to cross the press/open threshold and then the reverse threshold; (3) add production test hooks, rejected because tests should observe real public state.
- Chosen: approach 2, using the same `advanceTimeUntil` state-driven model that passed the reduced/disposal/visibility cases. No production change.
