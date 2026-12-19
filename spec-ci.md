# Spec — CI (spec-ci)

Current state: **no CI**. The plan.

## 1. Current state (verified)

- No `.github/workflows/` directory in the tree (only ISSUE_TEMPLATE and
  PULL_REQUEST_TEMPLATE).
- GitHub run history is **empty**; only dependabot graph updates appear in
  sibling-repo patterns — here `gh run list` returns nothing.
- Tests exist and run locally (`./gradlew test` with Robolectric), but
  nothing verifies them on a clean runner, and the native build is never
  exercised in CI.

## 2. Planned pipeline (roadmap §4)

```yaml
triggers:  push → master, pull_request → master
jobs:
  build (ubuntu-latest, JDK 17)
    - checkout
    - setup-java temurin 17, gradle cache
    - setup-android (sdkmanager licenses)
    - sdkmanager platforms;android-35 / build-tools;35.0.0 / ndk;26.3.11579264 / cmake;3.22.1
    - ./gradlew assembleDebug --no-daemon
    - ./gradlew test --no-daemon
    - upload APK artifact on success
    - ./gradlew assembleAndroidTest (emulator job, optional matrix)
```

## 3. Gate design

| Gate | Catches |
|---|---|
| assembleDebug | Kotlin + native compile, CMake, ABI flags |
| test | unit suite (CameraAppTest, RawCameraTest, EncodingTest, …) |
| instrumented run | CaptureIntegrationTest, Phase3 tests (needs emulator) |
| benchmark (informational) | Phase3BenchmarkTest numbers, non-gating |

## 4. What's missing (honest)

| Gap | Plan |
|---|---|
| No CI at all | roadmap §4 — this is the largest trust gap |
| No emulator matrix | starts with one API-30 emulator image |
| No Dependabot config | add `dependabot.yml` (gradle ecosystem) alongside CI |
| No x86 ABI | native tests on emulator require x86 lib or arm64-images — document |

## 5. Hygiene rules

1. Once CI lands, default branch stays green.
2. Docs-only pushes keep CI green (they touch none of the gates).
3. Native changes must pass `test` AND keep the golden-scalar equivalence
   tests green (roadmap §1).