# Motion design — current implementation

Superseded by the verified implementation and `docs/MOTION.md` on the `motion-library` branch.

The real system is app-local under `ui/motion/` and uses Material3 `MotionScheme` spec methods (`defaultSpatialSpec`, `fastSpatialSpec`, `slowSpatialSpec`, and effects equivalents). Older proposed APIs in this file—such as `MotionScheme.standard.easing`, `DampingRatioMedium`, `DampingRatioHighMedium`, custom drag detector class names, and unverified component wrappers—were speculative and must not be used.

Use `MotionRole`/`motionSpec`, the three override levels in `MotionTheme.kt`, `MotionAnimatedVisibility`, `MotionNavigation`, `motionListItem`, and `motionHorizontalDrag`. Direct gestures stop settling work on every delta and settle through `GESTURE_RELEASE`. Reduced motion resolves finite specs to `SnapSpec`. The `:app:checkMotionSpecs` CI task rejects raw animation specs outside `ui/motion` without `@MotionOverride(reason)`.
