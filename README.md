# EclipseLauncher

An Android Minecraft launcher built with Kotlin, Jetpack Compose, and Material 3. It currently handles accounts, instance metadata, Modrinth content, background tasks, and skin/cape previews. The game runtime is **not wired yet**; Play says so instead of performing mime.

## Modules

```text
EclipseLauncher/
├── app/                         Android app, Hilt graph, stores, Compose UI
│   └── src/main/java/me/shadow/eclipselauncher/
│       ├── data/               Room/MMKV/media stores, auth, API clients
│       ├── di/                 Dependency bindings
│       └── ui/
│           ├── components/     Reusable controls and dialogs
│           ├── motion/         Central motion tokens and primitives
│           ├── screens/        Navigation destinations
│           ├── state/          Focused async screen-state holders
│           ├── system/         System-bar ownership
│           └── theme/          Light/Urban schemes and theme reveal
├── skinwalker/                 Interactive player renderer and model assets
├── pose-math/                  Pure JVM geometry; Android-free by design
├── config/launcher.properties  Public endpoints and OAuth identifier defaults
└── docs/                       Architecture, configuration, motion, UI audits
```

Dependency versions live in `gradle/libs.versions.toml`. There is one source of truth, and it is not a version museum in the README.

## Themes

- **System default** follows the phone: Urban when dark, Light when light.
- **Urban** is always the fixed dark theme.
- **Light** is always the warm-neutral light theme.

Dynamic/Material You wallpaper colors are intentionally absent. Both schemes define their Material 3 surface, inverse, and fixed roles explicitly, with contrast tests for stock and custom elements.

## Configuration

Public service endpoints and the OAuth client identifier live in `config/launcher.properties`. Override a key with a matching environment variable or `-P` Gradle property:

```text
environment variable → Gradle property → checked-in public default
```

Values become `BuildConfig` fields and are read through `data/LauncherEnvironment.kt`. Tokens, signing material, and private API keys do not belong in that file. See `docs/CONFIGURATION.md`.

## State and errors

- Room-backed accounts, instances, and tasks expose `StateFlow` through their stores.
- Settings use typed MMKV storage and observable flows.
- Focused screen holders own instance-version and loader-loading state; small dialog/filter state stays local.
- Startup maintenance runs on application-scope IO work, never `runBlocking` before the first frame.
- Cancellation propagates. Network, storage, and UI boundaries return typed failures where the caller needs to act on them.

See `docs/ARCHITECTURE.md` for the ownership rules and naming conventions.

## Build and test in GitHub Actions

CI uses JDK 21, Android SDK 37.2, Build Tools 36.0.0, and the Gradle wrapper. The relevant commands are:

```bash
./gradlew testDebugUnitTest :pose-math:test
./gradlew :app:checkMotionSpecs
./gradlew assembleDebug
./gradlew bundleRelease
```

The `CI` workflow runs tests, motion checks, and the debug APK build. `main` also builds the release AAB. The `Pose Math` workflow runs the Android-free module when its paths change. Debug artifacts are published by GitHub Actions; no local build is required for the normal workflow.

## Documentation

- `docs/ARCHITECTURE.md` — modules, state ownership, naming, and errors
- `docs/CONFIGURATION.md` — environment overrides and secret boundaries
- `docs/MOTION.md` — motion roles, accessibility, and verification
- `docs/M3_ELEMENT_AUDIT.md` — current M3, native, and intentional custom UI
- `docs/ICON_AUDIT.md` — icon and artwork provenance
- `skinwalker/README.md` — renderer integration and verification

## License

TBD
