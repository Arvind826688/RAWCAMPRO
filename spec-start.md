# Spec — Getting Started (spec-start)

Zero to a build, then zero to contributing.

## 1. Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| JDK | 11 (compileOptions) / 17 recommended | AGP 8.5 requires JDK 17 for the build itself |
| Android SDK | 35 (compile), 30 (min) | `sdkmanager "platforms;android-35"` |
| NDK | 26.3.11579264 | declared `ndkVersion` |
| CMake | 3.22.1 | external native build |
| Gradle | wrapper (`gradlew`) | version catalog `gradle/libs.versions.toml` |

## 2. Build (CI parity — when CI exists)

```bash
./gradlew assembleDebug          # debug APK + native build
./gradlew test                   # unit tests (Robolectric + Mockito + coroutines-test)
./gradlew assembleAndroidTest    # instrumented test APK
./gradlew assembleRelease        # minify + shrink (unsigned)
```

Native code compiles only for the two declared ABIs (arm64-v8a,
armeabi-v7a) with per-ABI NEON flags (`-march=armv8-a+fp+simd`,
`-mfpu=neon`).

## 3. Run the app

Install `app/build/outputs/apk/debug/app-debug.apk` on a device with a RAW
camera (minSdk 30). Grant CAMERA + RECORD_AUDIO. A device is required for
full RAW capture tests (the emulator cannot provide a real RAW_SENSOR
sensor).

## 4. Project sketch

```
app/src/main/
  java/kotlin/com/raw/camera/
    MainActivity / RawCamApplication / ui/
    capture/    (camera2 sessions, burst, bracketing, HDR)
    processing/ (ISP, native facade, panorama, LUT, fusion)
    color/lut/  (CUBE parser + library)
    storage/    (DngExporter, native writer facade)
    audio/      (engine, bluetooth, config)
    benchmarks/ (StorageBenchmark)
  cpp/          (CMake: native_camera, demosaic, color_correction, simd, writer)
  assets/shaders/ (demosaic.comp, false_color.frag, hot_pixel_shader.frag)
```

## 5. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `assembleDebug` fails on native | NDK/CMake mismatch | install NDK 26.3.11579264 + CMake 3.22.1 |
| No RAW capture in preview | device lacks RAW_SENSOR support / headroom | check `RawCameraManager` characteristics; use a device with RAW |
| SIMD functions do nothing | placeholders by design | roadmap §1 — they are not yet implemented |
| Tests fail without device | instrumented tests need a device | run on hardware; unit tests run headless |
| Logs/screenshots in repo | committed debug artifacts | roadmap §4 cleanup |

## 6. Contributor quick-path

1. Read [plan.md](plan.md) §3 — the SIMD/stub claims are the current
   frontier.
2. `./gradlew test` green locally.
3. Follow [commits.md](commits.md); native changes need matching JNI facade
   tests.
4. Camera-permission changes need a [security.md](security.md) review.