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
- Advanced decorative effects without a product use case, sensor parallax, Lottie/Rive, screenshots, or claims about the user's phone.
- Layout, feature, navigation-structure, data, signing, or unrelated bug-fix changes.
- Local Gradle builds/tests. All verification runs in GitHub Actions through `gh`.
- Implementing every technique named in the brief where it would be arbitrary or distracting.
