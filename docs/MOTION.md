# EclipseLauncher motion system

## Philosophy

EclipseLauncher uses **restrained Material 3 motion**. Movement explains navigation, hierarchy, state, feedback, and direct manipulation; it is not decorative. Static content stays still, stock Material controls keep their built-in behavior, and advanced effects are not added without a real product use case.

The implementation is app-local under `app/src/main/java/me/shadow/eclipselauncher/ui/motion/`. It uses the resolved Material 3 `MotionScheme` and Compose APIs—no separate animation dependency.

## Tokens and roles

`MotionTheme` holds the Material scheme, reduced-motion policy, speed scale, semantic durations/springs, distances, and gesture thresholds. `MotionSpecResolver` maps intent to real Material specs:

| Role | Use |
|---|---|
| `ENTER` / `EXIT` | Appearance and removal |
| `PRESS` | Interruptible press feedback |
| `EXPAND` / `COLLAPSE` | Size and disclosure changes |
| `EMPHASIZE` | Rare, meaningful emphasis |
| `COLOR` / `FOCUS` | Effects, color, and focus feedback |
| `ICON_MORPH` | Caret/icon state changes |
| `PROGRESS` | Accurate progress changes |
| `GESTURE_RELEASE` | Settling after direct manipulation |
| `THEME` | The 1000 ms circular old/new theme reveal |

Call sites use `motionSpec<T>(role)` or higher-level primitives; they do not create raw `tween`, `spring`, `keyframes`, or `infiniteRepeatable` specs. A genuinely exceptional value requires a nearby `@MotionOverride(reason = "...")`. CI enforces this with `:app:checkMotionSpecs`.

## Overrides

- **App:** `MotionTheme(theme = ...)` at the root.
- **Subtree:** `MotionThemeScope(theme = ...)` for one feature without mutating its parent.
- **Per call:** `MotionValues`, combined with `MotionTheme.withOverrides(values)`.

Null override fields inherit the containing theme. Reduced motion can follow the system, be forced on, or be forced off for focused testing.

## Reduced motion and accessibility

The system animator duration scale is honored. At zero scale—or when reduced motion is forced—finite specs resolve to `SnapSpec`, preserving exact semantic final states. Direct dragging still follows the finger, while release settles immediately. Text, icons, and labels continue to communicate every state change; motion is never the only indicator.

## Implemented patterns

- `motionPress` / `rememberMotionPressState`: large preference, empty-instance, and Play surfaces; press/release resumes from the current value and velocity.
- `disclosureRotation`: shared caret behavior.
- `MotionAnimatedVisibility`: semantic `Default`, `Dropdown`, `Dialog`, `BottomSheet`, `Page`, and `Accordion` transitions.
- `MotionNavigation`: forward cover from the right, back restore from the left, plus predictive-back handling.
- `motionListItem`: keyed instance/account insertion, removal, and placement. Do not use it without stable keys.
- `motionHorizontalDrag`: direct horizontal input with bounds, cancellation, release targets, and disposal. The shared segmented primitive retains tap alternatives; Content Manager intentionally uses the original simple tap-only buttons.
- Theme changes: a 1000 ms expanding circle reveals the selected theme inside while the previous recorded theme remains outside. Alternating `GraphicsLayer` display lists avoid two live app compositions. A cached deterministic square pattern, low-alpha wash, and expanding rings texture the top content layer. Content identity is preserved.
- Task status colors: role-based interpolation without replacing component identity.
- `rememberLivelyIndication`: one shared indication node for default Material/raw clickables. It supplies a touch-point press bloom plus pointer-hover, keyboard-focus, and mobile hold-to-hover visuals. `HoldHoverStateMachine` owns timer, release, scroll, second-finger, re-press, and cancellation semantics; it is pure Kotlin and driven by `withFrameMillis`.
- `MotionSuccessToast`: readable text plus one finite check/pulse and six deterministic particles. Confirmation haptics default on and can be disabled with `hapticEnabled`; reduced motion resolves immediately. Check animation, particles, and auto-dismiss stop on disposal.
- `MotionIcon`: two-layer vector crossfade with sharpening blur on API 31+. Older APIs keep the crossfade without blur, reduced motion snaps, and the outgoing painter is decorative so accessibility exposes only the destination action. Brand bitmaps are not recolored.
- `MotionCrossfade`: state-only transitions for Settings pages, Content Manager tabs, CreateInstance loading/error/empty/content, and Home account/instance/empty states. Home passes account/selection snapshots so outgoing content never reads a new null selection.
- `rubberBandOverscroll`: bounded 72dp resistance with diminishing returns at both vertical list edges. Reverse input relaxes the offset before list scrolling resumes, release uses `GESTURE_RELEASE`, and reduced motion snaps back. It is applied to the version and instance lists with platform overscroll disabled locally, never stacked with a second glow.
- Single Compose-only splash: the crescent and M3 determinate progress appear immediately, complete a 450 ms fade/scale exit, and do not replay after pause or rotation. There is no AndroidX SplashScreen phase or artificial hold; disabled animations finish immediately.

Early release is a normal click and never highlights. A completed hold clears on release without emitting a separate long-click action. Scroll, second-finger input, cancellation, and disposal never emit a click. See `docs/ICON_AUDIT.md` for the exact Modpack and other icon sources.

## Focused UX audit

| Principle | Decision in the current UI |
|---|---|
| Fitts's law | Home header buttons and the account caret have 48dp targets; instance/play/create actions retain larger hit areas. Tests measure merged clickable bounds, not the smaller icon glyph. |
| Hick's and Miller's laws | Existing filters, menus, and pinned actions keep their compact choice sets. The UX pass adds no new navigation or control categories. |
| Doherty threshold | Input and readable state feedback begin immediately; no artificial delay, fake progress, or animation-gated action was added. Async work keeps real loading/progress state. |
| Postel's law | Vector blur degrades to crossfade before API 31, reduced motion has explicit fallbacks, and list release always returns to rest. Existing typed content/error states remain intact. |
| Jacob's law and frequency of use | Familiar back/header/list patterns stay in place. Frequent Play, instance selection, and Create actions retain their prominent existing locations. |
| Focus staging | Material dialogs and their existing scrims own focus; no second global dimming layer was introduced. |
| Animation principles | Press feedback, disclosure, finite success motion, and role-based transitions provide pose/follow-through where meaningful. Decorative anticipation, arcs, and blanket squash/stretch were not added to every control. |
| Solid drawing in 3D | The existing renderer, texture mapping, capes, and draw order are unchanged; this pass does not animate the model to simulate depth. |
| Progress and continuity | Loading stays honest. Version skeleton/error/content and last-instance/empty changes crossfade without replacing selection identity. |

## Deliberate non-goals

No blanket stagger, decorative parallax, sensor-driven effects, Lottie/Rive runtime, continuous particles, or gesture-only essential actions. The finite theme reveal is a scoped exception rather than a license for cinematic transitions elsewhere. Existing version-card entrance code is not duplicated with list fade/placement animation. Small header icons and stock switch/checkbox/radio internals are not independently re-animated.

## Engineering and verification

Animated values are created in composition and read in `graphicsLayer`/layout lambdas, not recomputed per frame. `Animatable` transitions resume from current state, and composition/drag lifecycles cancel work on disposal. Loading/progress must represent real operation state, never fabricated percentages.

The JVM/Robolectric suite uses controlled Compose clocks for role resolution, overrides, interruption/reversal, reduced motion, disposal, navigation continuity, keyed-list placement, accordion lifecycle, and direct-drag behavior. No screenshot tests or device-performance claims are used. Every milestone is built and tested in GitHub Actions; the final debug APK is published as a CI artifact.
