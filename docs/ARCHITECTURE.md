# Architecture

## Module responsibilities

- `:app` owns Android lifecycle, dependency injection, persistence, API clients, and Compose UI.
- `:skinwalker` owns player geometry, textures, animation, frame pacing, and preview gestures. It is a library, not an app.
- `:pose-math` owns pure JVM vectors, matrices, skeletons, and intersection math. Android imports are not allowed to sneak in wearing a fake moustache.

Keep new code in an existing responsibility layer. Do not create `feature/data/repository/impl` nesting for a two-function class.

## Dependency direction

`ui` reads stores and focused screen-state holders. Stores own persistence and typed API outcomes. `data` never composes UI. Hilt supplies process-wide dependencies through `EclipseContainer`; small interfaces such as `VersionCatalog`, `LoaderCatalog`, `ModrinthApi`, and `ProfileFetcher` keep network boundaries testable.

## State ownership

| State | Owner | Exposure |
|---|---|---|
| Accounts, instances, tasks | Room DAOs and their stores | `StateFlow` collected by `EclipseApp` |
| Settings | `SettingsStore` and MMKV | Typed values plus `StateFlow` |
| Minecraft version list | `VersionListState` | Cached/fresh data, loading, error |
| Loader selection/availability | `LoaderPickerState` | Data, selected loader, versions, expansion, failure |
| Dialogs, filters, temporary selections | The destination composable | Local Compose state |
| System bars | `SystemBarsOwner` | One desired visibility policy |
| Motion | `MotionTheme` and interaction-specific state machines | Tokens and scoped state |

Not every checkbox needs a ViewModel and a packed lunch. Hoist state when it outlives the screen, is shared, performs async work, or needs deterministic tests.

## Startup and async work

Application maintenance runs in independent application-scope IO jobs. Task recovery and Microsoft profile refresh do not block first content. Screen requests stay in composition-aware scopes; repository work moves to IO at the data boundary.

`CancellationException` is always rethrown. It is a lifecycle signal, not an “offline” snackbar.

## Error rules

- `MicrosoftAuth` converts transport failures into typed auth/profile outcomes; expired credentials require sign-in.
- Modrinth calls preserve empty results versus transport/JSON failure. Unknown progress stays indeterminate; real downloads report real fractions.
- Account refresh returns `Success`, `Offline`, `SignInRequired`, or `Failed`; the UI blocks duplicate taps and displays the relevant failure.
- Storage validates opaque media names, closes HTTP responses, and removes partial downloads on failure/cancellation.
- The SQLCipher passphrase is wrapped by Android Keystore and synchronously committed before Room opens. Corrupt wrapped data is not silently replaced, which would make the database unreadable.
- Logging is best-effort and must not crash the app. Unexpected programming errors are not relabeled as network failures.

## Naming and formatting

- PascalCase types and composables; camelCase functions/properties; UPPER_SNAKE_CASE constants.
- Function names describe the operation (`recoverInterruptedTasks`, not the generic `load`).
- Files take their primary type's name (`PlayerModel3D.kt`, not a generated `Kt` suffix).
- Four-space Kotlin indentation, LF, final newline, no wildcard or unused imports.
- Reusable UI lives in `ui/components`; focused async holders live in `ui/state`; motion specs stay in `ui/motion`.
- Delete code only with reference evidence covering Hilt, Room, resources, generated code, and reflection.

## Verification

All builds and tests run in GitHub Actions. Compose tests use the existing rule APIs and explicit clocks where intermediate states matter. Geometry and parsing tests stay on the JVM. Documentation does not claim phone rendering or performance from a green test log alone.
