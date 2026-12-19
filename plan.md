# RAWCAMPRO — Project Plan

**RAWCAMPRO** — an Android RAW camera application built with Kotlin and
C++17 (Android NDK), featuring custom compute/fragment shaders, scalar+SIMD
processing, burst capture, HDR controls, DNG export, LUT grading, and audio
capture.

> Status: **In Progress** — capture layer and native demosaic/color pipeline
> are implemented and tested (unit + instrumented); **the NEON/SIMD and
> compute-shader demosaic paths are placeholders** — this plan states the
> honest status table ([plan.md](plan.md) §3), correcting the README's
> claim that SIMD processing is complete ([spec-engine.md](spec-engine.md) §4).

---

## 1. Objectives

1. **Capture RAW photos** with full manual control (exposure, ISO, white
   balance, focus, metering) via Camera2 (`RAW_SENSOR` output).
2. **Process RAW in-app**: C++17 demosaic + color correction (scalar,
   implemented) with a designed NEON/SIMD acceleration path (not yet
   implemented) and GLSL shader pipeline (partially stubbed).
3. **Pro content workflows**: burst capture, HDR (+ metadata), exposure
   bracketing, focus bracketing, DNG export, LUT color grading, panorama,
   audio capture with Bluetooth routing.

## 2. Scope

### In scope
- Camera2 capture sessions (RAW_SENSOR, JPEG, video, preview surfaces),
  burst/bracketing/HDR engines, exposure & WB controllers, lens
  management, gyro logging, frame timestamp sync, raw frame buffer pool.
- Native C++17 processing (via JNI): demosaic (scalar bilinear,
  implemented), color correction (white balance gains, gamma, brightness,
  implemented), RGB→YUV conversion (implemented), DNG/JPEG writing
  (native fd writer implemented), NEON SIMD (placeholders, planned).
- GLSL shaders: demosaic compute shader (stub/gray fallback), false-color
  and hot-pixel fragment shaders.
- Kotlin processing: ISP pipelines, GpuIspProcessor, histogram, fusion,
  panorama, proxy encoder, LUT library (CUBE parser), DngExporter.
- Audio: AudioRecord engine (48 kHz, PCM16, RMS dBFS), Bluetooth manager,
  config.
- Tests: unit (6 files) + instrumented (4 files incl. phase-3 benchmark).

### Out of scope (explicitly)
- **Video recording** beyond preview/proxy-encoder scaffolding.
- **Cloud sync / sharing**.
- **iOS / desktop**.
- **Play Store publishing** (debug-focused; release config exists but no
  signed release yet).

## 3. Architecture status (honest table)

| Area | File(s) | Status |
|---|---|---|
| Capture sessions (Camera2) | `capture/CaptureSessionManager.kt` | Implemented (traced) |
| Burst capture | `capture/BurstCaptureEngine.kt` | Implemented (traced) |
| Exposure bracketing | `capture/BracketingManager.kt` | Implemented (traced) |
| HDR + metadata | `capture/HDRCaptureController.kt`, `HDRMetadataHandler.kt` | Implemented (traced) |
| Focus bracketing | `capture/FocusBracketingManager.kt` | Implemented (traced) |
| Exposure / WB controllers | `capture/ExposureController.kt`, `WhiteBalanceController.kt` | Implemented (traced) |
| Frame sync / gyro / lens | `capture/FrameTimestampSynchronizer.kt`, `GyroLogger.kt`, `LensManager.kt` | Implemented (traced) |
| Native demosaic (C++17) | `cpp/processing/demosaic.cpp` | Implemented (traced, scalar bilinear) |
| Native color correction | `cpp/processing/color_correction.cpp` | Implemented (traced) |
| Native SIMD (NEON) | `cpp/processing/simd_processing.cpp` | **Placeholder** (empty NEON body; scalar fallback) |
| GLSL demosaic compute | `assets/shaders/demosaic.comp` | **Stub** (gray fallback for compile check) |
| GLSL false-color / hot-pixel | `assets/shaders/*.frag` | Implemented (traced) |
| DNG export (Kotlin) + native writer | `storage/DngExporter.kt`, `cpp/io/native_writer.cpp` | Implemented (traced) |
| LUT grading | `color/lut/*` | Implemented (traced) |
| Audio engine | `audio/AudioEngine.kt` | Implemented (traced) |
| Tests | `app/src/test`, `app/src/androidTest` | Implemented (local); no CI to run them |
| CI | `.github/workflows` | **Missing** — no workflow exists |

## 4. Requirements (traceable claims only)

| # | Requirement | Status | Evidence |
|---|---|---|---|
| FR-1 | RAW_SENSOR capture in a Camera2 session | Implemented (traced) | `CaptureSessionManager` (RAW_SENSOR format constant) |
| FR-2 | JPEG + preview + video surfaces in one session | Implemented (traced) | same; `activeJpegSurface`, `activeVideoSurface` |
| FR-3 | Manual exposure / ISO / WB / focus | Implemented (traced) | `ExposureController`, `WhiteBalanceController` |
| FR-4 | Burst capture | Implemented (traced) | `BurstCaptureEngine.kt` |
| FR-5 | HDR capture + metadata | Implemented (traced) | `HDRCaptureController`, `HDRMetadataHandler` |
| FR-6 | DNG export | Implemented (traced) | `DngExporter.kt` + native fd writer |
| FR-7 | C++17 demosaic (bilinear, black/white level) | Implemented (traced) | `demosaic.cpp::process` |
| FR-8 | C++17 color correction (WB gains, gamma, brightness) | Implemented (traced) | `color_correction.cpp` |
| FR-9 | NEON SIMD acceleration | **Planned** | `simd_processing.cpp` empty `bilinearDemosaicNEON` |
| FR-10 | GPU compute demosaic | **Planned / stub** | `demosaic.comp` gray fallback |
| FR-11 | Audio capture + Bluetooth routing | Implemented (traced) | `AudioEngine`, `BluetoothAudioManager` |
| FR-12 | LUT color grading | Implemented (traced) | `color/lut/CUBEParser.kt` etc. |
| FR-13 | Unit tests for core logic | Implemented (local) | `CameraAppTest`, `RawCameraTest`, etc. |
| FR-14 | CI pipeline | **Missing** | no `.github/workflows` |

## 5. Milestones

| Milestone | Status |
|---|---|
| M1 — Capture layer (sessions, burst, bracketing, HDR) | Implemented (traced) |
| M2 — Native scalar demosaic + color correction | Implemented (traced) |
| M3 — DNG export + native writer | Implemented (traced) |
| M4 — Shaders (stub compute, real frag) | Partially implemented |
| M5 — NEON SIMD acceleration | **Planned** — [roadmap.md](roadmap.md) §1 |
| M6 — GPU demosaic completion | **Planned** — [roadmap.md](roadmap.md) §2 |
| M7 — CI pipeline | **Planned** — [roadmap.md](roadmap.md) §3 |

## 6. Risks & mitigations

| Risk | Mitigation |
|---|---|
| README overclaims SIMD (placeholders) | corrected in this plan; feature table marks traced-vs-planned |
| No CI → tests never verified on runner | roadmap §3 adds CI; `./gradlew test` runs locally with Robolectric |
| Large RAW processing is slow scalar | NEON path designed; GPU fallback; benchmark tests exist (`Phase3BenchmarkTest`) |
| Stray debug artifacts in repo (logs, screenshots, .idea/, .vscode/) | roadmap §4 cleanup (git rm + gitignore) |
| No LICENSE | roadmap §4 — the terms state the default-copyright consequence |