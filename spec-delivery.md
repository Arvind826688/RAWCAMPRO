# Spec — Delivery (spec-delivery)

Packaging, signing, release process.

## 1. Packaging shape

| Aspect | Value |
|---|---|
| Platform | Android (minSdk 30, target 35) |
| ABIs | arm64-v8a, armeabi-v7a (native lib bundled per ABI) |
| Versioning | versionName 1.0.0 / code 1 |
| Build types | debug (minify off), release (minify + shrink on) |
| Signing | none configured — release is unsigned today |

## 2. Build recipes

```bash
./gradlew assembleDebug
./gradlew assembleRelease     # needs signing config before distribution
./gradlew test
```

## 3. Release process (checklist — proposed to start)

1. CI green (roadmap §4 first — none exists today).
2. [changelog.md](changelog.md) updated; version bumped in
   `app/build.gradle.kts`.
3. Add a keystore + signingConfig (owner action — do not commit the
   keystore or password).
4. `assembleRelease` → attach APK to a tagged GitHub release.
5. Docs cross-links intact.

## 4. Sensitive surfaces

CAMERA + RECORD_AUDIO permissions; camera features required. Play policy:
RAW capture apps must respect EXIF privacy (location), and the app's usage
of legacy external-storage (`requestLegacyExternalStorage`) must be
reviewed for the targetSdk 35 era (scoped storage migration is roadmap
polish).

## 5. Rollback

APK downgrade via versionCode ordering; no server component.

## 6. Environment & secrets

No secrets at build time today (no signing). NDK/CMake pins are in the
Gradle catalog + CMake; Dependabot currently has no manifest config
(no dependabot.yml in tree) — roadmap §4 adds it with CI.

## 7. Compatibility

- API 30+ (Android 11+); RAW_SENSOR requires a supporting camera (device
  check via characteristics — `RawCameraManager`).
- Native lib only for arm ABIs (no x86/x86_64) — emulator builds need the
  x86 ABI or must run arm64 images.