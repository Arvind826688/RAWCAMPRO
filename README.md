# README — RAWCAMPRO

An Android RAW camera application built with Kotlin and C++17 (Android NDK),
featuring custom GLSL-shader scaffolding, scalar native processing, burst
capture, HDR controls, DNG export, LUT grading, and audio capture.

> **Status: In Progress.** Capture layer and native scalar demosaic/color
> pipeline are implemented with unit + instrumented tests; the **NEON SIMD
> and GPU compute demosaic paths are placeholders** (see the honest feature
> table in [plan.md](plan.md) §3). No CI workflow exists yet.

## Key Capabilities (Verified in Source)

- **Camera & Capture Pipeline** (`capture/`): `CaptureSessionManager` with
  RAW_SENSOR + JPEG + preview surfaces, `BurstCaptureEngine`,
  `BracketingManager` (exposure), `FocusBracketingManager`,
  `HDRCaptureController` + `HDRMetadataHandler`, `ExposureController`,
  `WhiteBalanceController`, `ImageReaderHandler`, `RawFrameBufferPool`,
  `FrameTimestampSynchronizer`, `GyroLogger`, `LensManager`/`LensSwitcher`.
- **Native C++17 Processing** (`app/src/main/cpp/`): scalar bilinear
  demosaic with black/white-level normalization (`demosaic.cpp`), color
  correction — WB gains, gamma, brightness (`color_correction.cpp`),
  RGB→YUV420 NV21 conversion, fd-based async writer with fsync
  (`native_writer.cpp`), JNI bridges (`native-lib.cpp`, `native_camera.cpp`).
  ⚠️ NEON SIMD functions are **placeholders** — [spec-engine.md](spec-engine.md) §4.
- **GPU Shaders** (`app/src/main/assets/shaders/`): `false_color.frag`,
  `hot_pixel_shader.frag` implemented; `demosaic.comp` is a **gray-fallback
  stub** for compile checks — [spec-engine.md](spec-engine.md) §5.
- **DNG & LUT** (`storage/`, `color/lut/`): `DngExporter` + native writer;
  CUBE LUT parser, LUT library manager.
- **Audio Engine** (`audio/`): `AudioEngine` (48 kHz stereo PCM16, RMS dBFS
  StateFlow), `BluetoothAudioManager`, configurable capture.
- **ISP & extras** (`processing/`): ISPPipeline (threaded), GpuIspProcessor,
  ProxyEncoder, PanoramaEngine, ImageFusionEngine, histogram, Log profile.
- **Tests & Benchmarks**: 6 unit-test files + 4 instrumented tests
  (`CaptureIntegrationTest`, `Phase3BenchmarkTest`, …); `StorageBenchmark`.

## Architecture

```mermaid
flowchart TD
    UI["Kotlin UI (MainActivity, RawCamApplication)"] --> Capture["Capture Layer (CaptureSessionManager, BurstCaptureEngine, BracketingManager)"]
    Capture --> JNI["JNI Bridge (native-lib.cpp, native_camera.cpp)"]
    JNI --> CPP["C++17 Native Processing (demosaic, color_correction, simd_processing, native_writer)"]
    Capture --> Shaders["GLSL Shaders (demosaic.comp, false_color.frag, hot_pixel_shader.frag)"]
    UI --> Audio["Audio Layer (AudioEngine, BluetoothAudioManager)"]
    UI --> DNG["DNG Export (DngExporter) + LUT (color/lut)"]
```

## Quick Start

### Prerequisites
- Android Studio (SDK 35, NDK `26.3.11579264`, CMake `3.22.1`)

### Build & test
```bash
./gradlew assembleDebug
./gradlew test                  # unit tests (Robolectric)
./gradlew assembleAndroidTest   # instrumented tests (device/emulator)
```

### License
No license file is currently present — see [commits.md](commits.md) §5 for
the maintainer decision and the [terms-of-service.md](terms-of-service.md)
note on default copyright.

## Documentation

| Document | Purpose |
|---|---|
| [plan.md](plan.md) | Objectives, scope, honest status table |
| [roadmap.md](roadmap.md) | Acceleration + CI + hygiene plan |
| [changelog.md](changelog.md) | Version history (Keep a Changelog) |
| [spec-engine.md](spec-engine.md) | Capture engine + native processing |
| [spec-backend.md](spec-backend.md) | Modules, build, JNI surface |
| [spec-data.md](spec-data.md) | RAW/DNG data flow |
| [spec-ux.md](spec-ux.md) | Camera UI/UX |
| [spec-delivery.md](spec-delivery.md) | Build & release process |
| [spec-ci.md](spec-ci.md) | CI plan (currently none) |
| [spec-errors.md](spec-errors.md) | Error handling |
| [spec-i18n.md](spec-i18n.md) | Localization posture |
| [spec-visual.md](spec-visual.md) | Presentation standards |
| [spec-start.md](spec-start.md) | Getting-started guide |
| [security.md](security.md) | Threat model (camera permissions) |
| [privacy-policy.md](privacy-policy.md) | Data handling |
| [terms-of-service.md](terms-of-service.md) | Usage terms |
| [research-log.md](research-log.md) | Research sources & findings |
| [glossary.md](glossary.md) | Terminology |
| [decisions.md](decisions.md) | Architecture decision records |
| [commits.md](commits.md) | Commit conventions & history |
| [play-listing.md](play-listing.md) | Hands-on scenarios |

Pre-existing: [docs/](docs/) (ARCHITECTURE, CAMERA_CONTROL_GUIDE, SETUP,
TROUBLESHOOTING, PHASE_2/3), [docs/CAMERA_CONTROL_GUIDE.md](docs/CAMERA_CONTROL_GUIDE.md)