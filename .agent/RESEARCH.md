# RESEARCH

## 2026-12-13 — UX test and overscroll API verification
- Official synchronization guidance says `advanceTimeUntil` advances frame by frame until a Compose-state condition holds; fixed delays are rounded to frames and are not a substitute for a complete state condition: https://developer.android.com/develop/ui/compose/testing/synchronization and https://developer.android.com/reference/kotlin/androidx/compose/ui/test/MainTestClock.
- Compose UI/test/unit 1.12.1 resolved AARs were inspected directly. `AssertionsKt.assertCountEquals` is a static extension on `SemanticsNodeInteractionCollection`; `DpRect` has `left/top/right/bottom` members, while `DpKt.getWidth`/`getHeight` are extensions. Official examples also show the required `assertCountEquals` import: https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteractionCollection and https://developer.android.com/reference/kotlin/androidx/compose/ui/unit/DpRect.
- Foundation 1.12.1 and current official docs support `LocalOverscrollFactory provides null` to suppress platform overscroll; it replaces the deprecated configuration local: https://developer.android.com/reference/kotlin/androidx/compose/foundation/package-summary. Nested-scroll pre/post scroll/fling phases are documented at https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers. The AndroidX offset-overscroll sample provides the reference relaxation/release algorithm: https://github.com/androidx/androidx/blob/androidx-main/compose/foundation/foundation/samples/src/main/java/androidx/compose/foundation/samples/OverscrollSample.kt.
- Haptic feedback is under `androidx.compose.ui.hapticfeedback` in the resolved UI 1.12.1 artifact, including `HapticFeedbackType.Confirm`; the initially guessed `ui.haptics` package was wrong and was not used.

## 2026-12-13 — Compose test v2 migration
- Official guide maps `androidx.compose.ui.test.junit4.createComposeRule` and `createAndroidComposeRule` to the same functions under `junit4.v2`. StandardTestDispatcher queues work, while `waitForIdle`/`runOnIdle` handles synchronization; controlled clocks can use `mainClock.scheduler.runCurrent()` when needed: https://developer.android.com/develop/ui/compose/testing/migrate-v2.
- Migrated imports only as the first test-only step. All existing manual clocks, loading assertions, and behavioral expectations remain unchanged; CI must confirm no v1 timing assumptions were hidden.

## 2026-12-13 — Environment configuration sources
- Android officially supports generated custom `BuildConfig` fields via `buildConfigField`: https://developer.android.com/build/gradle-tips#share-custom-fields.
- Gradle `ProviderFactory.environmentVariable`, `gradleProperty`, and `provider` support the planned precedence environment → `-P` Gradle property → checked-in public defaults without printing values: https://docs.gradle.org/current/javadoc/org/gradle/api/provider/ProviderFactory.html.

## 2026-12-13 — Cleanup API verification
- Compose `HoverInteraction.Exit` exposes `enter`, and `FocusInteraction.Unfocus` exposes `focus`; exit events must be matched to those source interactions rather than compared to the stored Enter/Focus object itself. Verified AndroidX source: https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/foundation/foundation/src/commonMain/kotlin/androidx/compose/foundation/interaction/HoverInteraction.kt and https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/foundation/foundation/src/commonMain/kotlin/androidx/compose/foundation/interaction/FocusInteraction.kt.
- `java.time.OffsetDateTime` is available at the project's minSdk 26 and parses the Mojang ISO timestamps without nullable SimpleDateFormat/Date platform-type warnings. Existing VersionRepository tests remain the behavior check.

## 2026-12-12 — WSP theme and loading evidence
- Official Compose M3 theming guidance: derive schemes from brand colors, pair each container with its matching `on*` role, and choose light/dark from system theme. Mismatched container/content roles are explicitly the poor-contrast example: https://developer.android.com/develop/ui/compose/designsystems/material3 and https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary.
- Existing `ContentManagerScreen.kt` and `ModpackBrowserScreen.kt` already use M3 Expressive `LoadingIndicator`; the two user-reported instance-creation screens and several other screens still use classic `CircularProgressIndicator`. Direct tracked-source inventory replaces failed subagent audits.
- `Theme.kt:185-192` currently maps System dark to EclipseDark and Urban light to UrbanLight, contradicting the new fixed Urban-dark/System selection requirement. `EclipseLightColorScheme` is the generic blue/white palette; the existing UrbanLight neutral palette is the coherent starting point for the redesign.
- Verified M3 Expressive indeterminate `LoadingIndicator(modifier, color, polygons)` signature, `progressSemantics()`, and `ExperimentalMaterial3ExpressiveApi` from AndroidX source: https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/LoadingIndicator.kt. Existing project call sites prove the same modifier/color API resolves in the app's M3 version.
- CI compiler-output cleanup leads for W6: redundant null assertions/safe calls in AccountStore, MediaStorage, MicrosoftAuthScreen, ModpackBrowserScreen; always-left Elvis in VersionRepository; nullable SimpleDateFormat/Date warnings in VersionRepository; Room Migration parameter naming; data-class copy visibility and interaction-type comparisons in LivelyInteraction; unchecked MetaResult casts in instance creation; deprecated String.capitalize and redundant when else in SettingsScreen. These are recorded for their module audits, not fixed blindly in the theme batch.

## 2026-12-12 — System bars and dynamic/M3 follow-up
- Exhaustive source/resource search found direct bar hiding only in SkinCustomizationDialog before centralization. No `FLAG_FULLSCREEN`, `systemUiVisibility`, fullscreen theme items, `systemBarsBehavior`, or `android:configChanges` exist. MainActivity splash/enableEdgeToEdge and Activity resume/focus/config are additional reapply boundaries.
- New design: pure `systemBarsVisible(isFullscreenModel)=!isFullscreenModel`; one MainActivity SystemBarsOwner and WindowSystemBarsController adapter; CompositionLocal reports dialog enter/exit/dispose. Pause skips window work; resume/focus/config/splash reapply. No transient-by-swipe behavior is configured.
- Tests now use fake SystemBarsController and real CompositionLocal dialog wiring, not platform visibility in Robolectric. Lifecycle coverage: enter, exit, dismiss/dispose, config, pause/resume, focus gain, and splash exit.

## 2026-12-11 — Six-item API/behavior checks
- M3 Badge accepts `modifier`, `containerColor`, `contentColor`, and short text content; it can be aligned inside the existing Installed Box without a custom badge component: https://developer.android.com/reference/kotlin/androidx/compose/material3/Badge.composable
- M3 determinate LinearProgressIndicator takes `progress: () -> Float`; the Float overload is deprecated: https://developer.android.com/reference/kotlin/androidx/compose/material3/LinearProgressIndicator.composable
- Cape validation uses `CapeTextureLayout.scaleFor` in both picker and URL paths. Accepted: legacy 22x17 and integer multiples of 64x32 with scale 1..16 (up to 1024x512), including non-power-of-two 3x. Fractional scales and scale 17+ reject. Existing renderer normalizes HD and maps legacy 22x17 to the full logical 64x32 unwrap.
- Only SkinCustomizationDialog hides system bars. Fullscreen now uses DisposableEffect and restores `decorFitsSystemWindows` and all system bars on exit/dispose.

## 2026-12-11 — Theme production data flow and diagnostic design
- Write: `SettingsScreen.kt:292` -> `SettingsStore.setThemeMode(mode)`. Observable lives at `SettingsStore.kt:46` as `MutableStateFlow<ThemeMode>`; setter writes MMKV and `.value` at :168-170. `SettingsStoreThemeTest` proves immediate emission/persistence.
- Read/provider: `EclipseApp.kt:144` calls `themeModeFlow().collectAsState()`, then :216 calls `EclipseTheme`. `Theme.kt:244-262` derives target scheme and provides `MaterialTheme`; `TerraformThemeTransition.kt:69-75` owns effect state. Test now mirrors this exact path with real SettingsStore, not a local ColorScheme holder.
- `SemanticsNodeInteraction.printToString(maxDepth)` returns merged/unmerged trees for failure diagnostics: https://developer.android.com/reference/kotlin/androidx/compose/ui/test/SemanticsNodeInteraction
- Pure scheme mapping is `schemeFor(ThemeMode, systemDark, dynamicScheme?)`; JVM tests assert exact colors for every mode/darkness and a supplied dynamic scheme. Compose tests assert only primitive ThemeMode/progress.

## 2026-12-10 — Rollback/cape/motion/splash/theme follow-up
- `origin/main` Content Manager tabs are two immediate 44 dp buttons in the original padded row; no overlay or swipe. Only that composable and its imports are rollback scope.
- Vanilla cape is 10×16×1, attaches at the upper back and sits at a slight angle: https://minecraft.wiki/w/Cape. Standard six-face 64×32 unwrap is documented at https://client.leicraftmc.de/docs/creators/capes; Mojang geometry attachment confirms body parenting and box dimensions: https://bugs.mojang.com/api/issue-attachment-get?attachmentId=574402.
- ZL2 PetLib marks cape materials separately and selects texture per draw item; `AccountElements.kt` passes independent skin/cape bytes to `PetModelView`. Source repository: https://github.com/ZalithLauncher/ZalithLauncher2. Its animation utilities centralize durations, use graphicsLayer transforms/spring shapes, and Material3 expressive MotionScheme. Techniques only; do not copy GPL code.
- Xiaomi public pages emphasize responsive light, spatial continuity, flexible frameworks, rendering pipelines, and workload efficiency: https://hyperos.mi.com/ and https://os1.hyperos.mi.com/. These are principles, not reusable Android animation APIs.
- Compose draw-phase/lambda modifiers reduce composition/layout work; cache draw paths with `drawWithCache`: https://developer.android.com/develop/ui/compose/performance/modifier-phases and https://developer.android.com/develop/ui/compose/graphics/draw/modifiers.
- Material3 physics uses springs for interruptible spatial motion and effects without overshoot: https://m3.material.io/styles/motion/overview/how-it-works.
- Official SplashScreen docs specify `androidx.core:core-splashscreen:1.2.0`, `installSplashScreen()` before `super.onCreate`, and manual `remove()` after a custom exit: https://developer.android.com/develop/ui/views/launch/splash-screen.
- `rememberGraphicsLayer` is `androidx.compose.ui.graphics.rememberGraphicsLayer`; record/drawLayer are under `androidx.compose.ui.graphics.layer`. Use the DrawScope `record(size) { drawContent() }` extension for content capture; Compose release notes specifically warn against the member overload for this case: https://developer.android.com/jetpack/androidx/releases/compose-ui and https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/layer/GraphicsLayer.
- Robolectric `robolectric.dependency.dir` always uses local jars and never downloads missing SDKs; declare every requested artifact or tests fail `Path is not a file`: https://robolectric.org/blog/2023/11/11/improving-android-all-downloading/. CI's exact requested build-7 artifacts are API 26 `8.0.0_r4-robolectric-r1-i7`, API 31 `12-robolectric-7732740-i7`, and existing API 34 `14-robolectric-10818077-i7`.
- Maven Central publishes both API 26 and 31 build-7 artifacts. CI 48733734125 proved `robolectricSdk` resolves only API 34 because Gradle selects the highest version when one configuration requests multiple versions of the same module: https://docs.gradle.org/current/userguide/graph_resolution.html. Per user instruction, only API 34 coverage is needed; retain its single working declaration instead of adding multi-SDK configurations.
- Existing theme already lerps all M3 color roles without recreating content; `MotionDuration.THEME_SWITCH` is 350 ms and must become exactly 750 ms for the new shared color/contour progress.

## 2026-12-08 — Verified motion APIs for the resolved stack
- Material3 `MotionScheme` exposes only `defaultSpatialSpec`, `fastSpatialSpec`, `slowSpatialSpec`, and matching effects-spec methods; `standard.easing`/`emphasized.easing` are invalid. https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme
- Compose `Spring` provides `DampingRatioNoBouncy`, `LowBouncy`, `MediumBouncy`, `HighBouncy`; there is no `DampingRatioMedium` or `DampingRatioHighMedium`. https://developer.android.com/reference/kotlin/androidx/compose/animation/core/Spring
- Navigation 3 supports `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec`; directional slide offsets are pixel `Int` values. https://developer.android.com/guide/navigation/navigation-3/recipes/animations
- Resolved versions are declared in `gradle/libs.versions.toml`: Compose BOM 2026.09.00, Material3 1.5.0-beta02, Navigation3 1.2.0. The cached animation-core artifact is 1.12.1.
- Compose testing with `autoAdvance = false`: `runOnIdle` does not trigger recomposition; use `advanceTimeByFrame`/`advanceTimeBy`, and `advanceTimeUntil` for conditions driven by the test clock. https://developer.android.com/develop/ui/compose/testing/synchronization
- Navigation3 1.2.0 AAR inspection confirms transition receivers use `androidx.navigation3.scene.Scene<T>` and predictive-pop lambdas include an edge `Int` parameter. `MotionNavigation.kt` is generic over the route type.
- Compose drag detection waits for touch slop by default and reports the amount beyond slop as the first drag delta; direct-manipulation tests must not equate pre-slop pointer movement with post-slop offset. https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/foundation/foundation/src/commonMain/kotlin/androidx/compose/foundation/gestures/DragGestureDetector.kt
- Custom indication should implement `IndicationNodeFactory` and return a `Modifier.Node`/`DrawModifierNode`; legacy `IndicationInstance` is error-deprecated in the resolved stack. https://developer.android.com/develop/ui/compose/touch-input/user-interactions/migrate-indication-ripple
- ComposeTestRule.waitUntil supports `conditionDescription` but does not advance a paused clock; use `mainClock.advanceTimeUntil` for clock-driven conditions. https://developer.android.com/reference/kotlin/androidx/compose/ui/test/junit4/ComposeTestRule and https://developer.android.com/reference/kotlin/androidx/compose/ui/test/MainTestClock
- `PointerInputModifierNode` provides `onPointerEvent` and `onCancelPointerInput` for up/cancel/second-finger/out-of-bounds paths without replacing button click handling. https://developer.android.com/reference/kotlin/androidx/compose/ui/node/PointerInputModifierNode
- `MainTestClock` drives recompositions, `LaunchedEffect` coroutines, and animation frames; with `autoAdvance=false`, recomposition requires a produced frame and an animation receives its start time only after the state-change frame. https://developer.android.com/reference/kotlin/androidx/compose/ui/test/MainTestClock and https://developer.android.com/develop/ui/compose/testing/synchronization
- Compose's deterministic animation testing guidance uses `mainClock.autoAdvance=false` followed by explicit `advanceTimeBy`; this supports observing the actual indicator state rather than changing production timing. https://developer.android.com/develop/ui/compose/animation/testing
- `SemanticsNode.unclippedBoundsInRoot` uses the outermost important semantics modifier's coordinator; therefore a `testTag` applied before `offset` reports pre-offset bounds. Place the tag after the offset to measure the moved surface. Verified in `SemanticsNode.findCoordinatorToGetBounds` / `findSemanticsModifierNodeToGetBounds`: https://raw.githubusercontent.com/androidx/androidx/androidx-main/compose/ui/ui/src/commonMain/kotlin/androidx/compose/ui/semantics/SemanticsNode.kt
: Minecraft Profile API

## Official Sources
1. **Minecraft Wiki - Mojang API**: https://minecraft.wiki/w/Mojang_API
2. **Mojang API Docs (gapple)**: https://mojang-api-docs.gapple.pw/needs-auth/change-skin
3. **OpenAPI Spec (apis.io)**: https://apis.io/apis/mojang/mojang-profile-api

## Profile API Endpoint
- **GET** `https://api.minecraftservices.com/minecraft/profile`
- **Auth**: `Authorization: Bearer <access_token>` (Minecraft access token from XSTS exchange)
- **Error**: HTTP 401 if token missing/invalid

## Response Format (AuthenticatedProfile)
```json
{
  "id": "player UUID without hyphens",
  "name": "username",
  "skins": [
    {
      "id": "skin UUID",
      "state": "ACTIVE" | "INACTIVE",
      "url": "https://textures.minecraft.net/texture/...",
      "variant": "CLASSIC" | "SLIM",
      "alias": "skin nickname (optional)"
    }
  ],
  "capes": [
    {
      "id": "cape UUID",
      "state": "ACTIVE" | "INACTIVE",
      "url": "https://textures.minecraft.net/texture/...",
      "alias": "cape display name (optional)"
    }
  ],
  "profileActions": ["FORCED_NAME_CHANGE", ...]
}
```

## Texture Host
- `textures.minecraft.net` - serves **HTTPS** (also accessible via HTTP but Android blocks cleartext)
- Current code normalizes `http://` → `https://` in `normalizeTextureUrl()` - CORRECT

## Key Fields for Launcher
- **Active skin**: first skin with `state == "ACTIVE"` → use its `url` and `variant`
- **Active cape**: first cape with `state == "ACTIVE"` → use its `url`
- **Skin variant**: `CLASSIC` = Steve model (4px arms), `SLIM` = Alex model (3px arms)
- **Legacy skins**: 64x32 supported (current validation allows 64x64 or 64x32)

## Current Code Analysis (MicrosoftAuth.kt)
- Lines 75-132: `parseMinecraftProfile()` - correctly extracts ACTIVE skin/cape, normalizes URLs
- Line 97-98: `activeSkin` / `activeCape` computed properties - CORRECT
- Line 135-136: `normalizeTextureUrl()` - normalizes http→https - CORRECT
- Line 63-72: `MsLoginResult` includes `skinVariant` but it's **NOT stored in Account model**
- Line 210-212: `skinUrl`, `skinVariant`, `capeUrl` passed to `MsLoginResult`

## Account Model Gap (Models.kt)
- `Account` has `skinFileName`, `capeFileName` but **NO `skinVariant` field**
- This means SLIM variant is lost → renders as CLASSIC (wrong model for Alex skins)

## MediaStorage Gap
- Downloads images but **no content-addressed caching by texture hash**
- No placeholder/fallback handling in UI
- No background refresh on app start/token expiry

## Display Points (All use skinFileName/capeFileName from Account)
1. **HomeScreen.kt:201-205** → `SkinHeadFace` (static head avatar)
2. **AccountSwitcherDialog.kt:130-134** → `SkinHeadFace`
3. **AccountsScreen.kt:288-292** → `SkinHeadFace` in AccountRow
4. **SkinCustomizationDialog.kt:179-186** → `SkinModelStage` → `SkinModelView` (3D model)
5. **SkinModelView.kt:120-155** → loads skin/cape bitmaps, creates `PlayerRig`

## Customization Entry Points
1. **AccountsScreen.kt:324-331** - Dress button (ALWAYS shown, should hide for Microsoft)
2. **SkinCustomizationDialog.kt:192** - Pick/clear actions guarded by `canCustomize` (correctly false for Microsoft)
3. **HomeScreen** - Head click opens AccountsScreen (not direct customize)

## Hypotheses to Test
a. ✅ Profile requested, skins/capes parsed correctly (code looks correct)
b. ❓ Profile request fails silently - need to check error handling
c. ✅ URLs normalized to HTTPS (normalizeTextureUrl does this)
d. ✅ Display code handles both account kinds (uses skinFileName from Account)
e. ✅ Skin loaded once at sign-in, never refreshed - **CONFIRMED GAP**

## Fix Priority
1. Add `skinVariant` to Account model and propagate through storage
2. Use `skinVariant` in SkinHeadFace and SkinModelView for SLIM rendering
3. Add texture-hash-based caching in MediaStorage
4. Add profile refresh on app start / token expiry for Microsoft accounts
5. Hide dress button for Microsoft accounts in AccountsScreen
6. Add JVM tests for parsing, HTTP, and UI wiring