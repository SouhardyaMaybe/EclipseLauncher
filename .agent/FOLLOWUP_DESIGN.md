# Follow-up implementation design

## R1 — Content Manager only
Restore `origin/main`'s `ContentSegmentedControl`: two equal 44 dp buttons in the original padded row, immediate selected backgrounds, no sliding overlay and no swipe gesture. Restore only its required imports and remove only the now-unused shared-control import. Keep `MotionCrossfade`, every other screen, shared `MotionSegmentedControl`, and all feedback unchanged.

## R2 — Cape controls and renderer
- UI: under the existing local-customization controls, add Pick Cape and Clear Cape using existing `DialogActionButton`, launcher, validation, strings, and `account.capeFileName`. Microsoft keeps the existing model-only behavior but displays its stored cape. Pass the cape filename in normal and fullscreen modes.
- Loading: `produceState`/`loadCape` keyed by media and filename; null means no usable cape. No blocking decode on the UI thread and no artificial default cape.
- Geometry: add a `cape` child to the torso in both JSON variants. Vanilla-compatible box is 10 wide ×16 high ×1 deep with all six faces. Place it behind the torso with a small clearance and a restrained static backward angle; it inherits torso yaw/emote transforms. Do not alter existing skin geometry, culling, or draw order algorithm.
- UVs on a 64×32 logical layout: top (1,0,10×1), bottom (11,0,10×1), left edge (0,1,1×16), outside (1,1,10×16), right edge (11,1,1×16), inside (12,1,10×16). Normalize once in JSON; HD uses the same proportions. Handle legacy 22×17 as a cropped unwrapped layout rather than sampling only its top-left 22/64 area.
- Rendering: mark cape faces as a separate texture domain, skip that subtree when no cape exists, use a cape-specific `Paint`/`BitmapShader`, and select skin/cape dimensions per face. Reuse projection, depth sorting, face culling, lighting, and frame pacing. Recreate only the cape paint when the bitmap changes.
- Tests: exact six UV rectangles and geometry for both variants, cape exclusion without a texture, cape-face texture tagging/projection, legacy/HD sampling rules, UI controls/filename plumbing, and existing skin-geometry regressions unchanged.

## R3 — Motion research application
- ZL2 uses centralized animation durations, `graphicsLayer` transforms, Material3 expressive motion, spring-animated shapes, and a distinct cape material in PetLib. Use techniques, not GPL code.
- Xiaomi's public material emphasizes responsive light/feedback, spatial continuity, flexible frameworks, and rendering/workload efficiency. Existing touch bloom already fits the feedback principle; do not imitate proprietary glass/shader effects or add continuous decoration.
- Apply draw-phase state reads and cached paths to the new theme overlay. Keep animations finite, interruptible, reduced-motion aware, and app-local. No claim of guaranteed zero dropped frames.

## R4 — Splash
Use `androidx.core:core-splashscreen:1.2.0` (official documentation's current stable example, well older than 14 days), `Theme.SplashScreen`, existing crescent vector, and existing background color. Call `installSplashScreen()` before `super.onCreate`. No keep-on-screen condition or network wait. Use a short, cancellable fade/scale exit and always call `remove()`; respect system animator duration scale by removing immediately when animation is disabled.

## R5 — 750 ms terraform theme transition
- Change only `MotionRole.THEME` duration from 350 to 750 ms.
- Replace per-frame color interpolation with one shared transition state: the live tree installs the exact selected theme once, while alternating recorded layers preserve the outgoing theme. Retarget from the latest recorded layer on rapid changes and keep content remembered/mounted.
- User-approved visual: old theme remains outside an expanding circle; new theme is inside. Surround the circular edge with a deterministic randomized square/pixel texture so the reveal feels like terrain forming rather than a flat wipe.
- Implemented with one live content tree and two alternating `GraphicsLayer` display lists. Draw the selected live theme, then draw the previous layer with `ClipOp.Difference` outside the circle. No bitmap persistence, dual app composition, or per-frame color writes.
- Cache the circular clip path and deterministic square-edge geometry; scale/fade in the draw phase, skip at rest, and avoid per-frame random generation or full-screen duplicated composition. No particles, blur loop, or shader dependency.
- Reduced motion resolves through the existing snap spec: final colors immediately and no overlay.
- Tests: exact 750 ms token, intermediate/final visual state, content identity, interruption, old/new circle masking, square-edge determinism/bounds, reduced-motion/disposal behavior.

## Verification
Static JSON/resource checks only locally. All Gradle builds/tests run in GitHub Actions via `gh`. Push only `motion-library`; no screenshots, secrets, signing changes, phone claims, or test-count reporting.

## Research sources
- Vanilla cape dimensions/appearance: https://minecraft.wiki/w/Cape
- Cape UV layout: https://client.leicraftmc.de/docs/creators/capes
- Mojang geometry attachment showing 10×16×1 cape and body parent: https://bugs.mojang.com/api/issue-attachment-get?attachmentId=574402
- ZL2 cape preview call/separate texture parameter: `AccountElements.kt` and PetLib `model.rs`/`render.rs`, fetched from https://github.com/ZalithLauncher/ZalithLauncher2
- ZL2 motion files: `AnimationUtils.kt`, LayerController `Animations.kt`, theme `Theme.kt` from the same repository; techniques only, no copied implementation.
- Xiaomi public design/performance principles: https://hyperos.mi.com/ and https://os1.hyperos.mi.com/
- Compose performance phases/deferred reads: https://developer.android.com/develop/ui/compose/performance/modifier-phases and https://developer.android.com/develop/ui/compose/graphics/draw/modifiers
- Material physics: https://m3.material.io/styles/motion/overview/how-it-works
- Splash API and 1.2.0 dependency: https://developer.android.com/develop/ui/views/launch/splash-screen and https://developer.android.com/reference/kotlin/androidx/core/splashscreen/SplashScreen
