# Configuration

## Public defaults

`config/launcher.properties` contains public endpoints, request timeout, User-Agent, Modrinth roots, Microsoft OAuth endpoints/client identifier, and Minecraft/loader metadata URLs. These are configuration values, not credentials.

The OAuth client ID is an identifier. Refresh tokens, access tokens, signing keys, passwords, and private provider keys are secrets and must never be added to this file.

## Override precedence

Every key can be overridden by a matching environment variable or `-P` Gradle property:

```text
ECLIPSE_* environment variable → -P ECLIPSE_* Gradle property → config/launcher.properties
```

Examples of keys include `ECLIPSE_NETWORK_TIMEOUT_MS`, `ECLIPSE_MODRINTH_API_ROOT`, `ECLIPSE_MICROSOFT_CLIENT_ID`, and `ECLIPSE_MOJANG_MANIFEST_URL`. Use the complete list in the properties file; there is no second hand-maintained registry here to go stale.

For a local endpoint override, pass the property through your CI environment rather than committing a machine-specific file:

```bash
./gradlew assembleDebug -P ECLIPSE_MODRINTH_API_ROOT=https://api.modrinth.com/v2
```

The example uses the public default intentionally. Real private values belong in your CI secret store, not in shell history shared as a party trick.

## Runtime path

`app/build.gradle.kts` validates nonblank values, generates `BuildConfig` fields, and escapes string values. `data/LauncherEnvironment.kt` is the only runtime adapter for these fields. Clients use that adapter instead of scattering URLs through source files.

Defaults preserve production services, so CI requires no secret setup. Override tests should use fake clients/catalogs rather than pointing the test suite at somebody's experimental server.

## Local and secret configuration

`local.properties`, `*.local.properties`, keystores, and other local secret patterns are ignored by Git. Do not print overrides in CI logs, documentation, exception messages, or test output.
