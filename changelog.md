# Changelog

All notable changes to this project are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased] — acceleration + CI + hygiene planned

Documented in [roadmap.md](roadmap.md) §1–3; **no code changed** during the
documentation restoration. Summary of planned items:

- Real NEON SIMD demosaic (`simd_processing.cpp` is a placeholder today).
- Complete the GLSL compute demosaic (`demosc.comp` is a gray-fallback stub).
- CI pipeline (none exists), instrumented-test matrix.
- Debug-artifact cleanup, LICENSE, release signing.

## [1.0.0] — initial implementation (as committed, 2026-12-18)

### Added
- **Camera2 capture layer** (`capture/`): `CaptureSessionManager` (RAW_SENSOR
  + JPEG + preview + video surfaces, suspendable session creation),
  `BurstCaptureEngine`, `BracketingManager` (exposure), `FocusBracketingManager`,
  `HDRCaptureController` + `HDRMetadataHandler`, `ExposureController`,
  `WhiteBalanceController`, `ImageReaderHandler`, `RawCameraManager`,
  `RawFrameBufferPool`, `DualPipeline`, `FrameTimestampSynchronizer`,
  `GyroLogger`, `LensManager`/`LensSwitcher`, `CaptureState`.
- **Native C++17 processing** (`cpp/`, CMake 3.22.1, NDK 26.3, ABI
  arm64-v8a/armeabi-v7a): scalar bilinear demosaic with black/white-level
  normalization + timing stats (`DemosaicProcessor::process`), color
  correction (WB gains, gamma modes, brightness), RGB→YUV420 conversion
  (scalar), fd-based async writer with `fsync` + fadvise design, JNI
  bindings (`native_camera.cpp`, `native-lib.cpp`).
- **GLSL shaders** (`assets/shaders/`): `demosaic.comp` (compute stub),
  `false_color.frag`, `hot_pixel_shader.frag`.
- **Kotlin processing** (`processing/`): `ISPPipeline`, `ThreadedISPPipeline`,
  `GpuIspProcessor`, `NativeProcessor` (JNI facade), `ProxyEncoder`,
  `PanoramaEngine`, `ImageFusionEngine`, `DirectLogProcessor`,
  `ColorCorrectionController`, `LogProfileManager`, `HistogramCalculator`,
  `TimestampAdjuster`.
- **LUT grading** (`color/lut/`): `CUBEParser`, `LUT3DData`, `LUTLibraryManager`.
- **Storage**: `DngExporter` (Kotlin) + `NativeWriter` (JNI fd writer).
- **Audio** (`audio/`): `AudioEngine` (AudioRecord, 48 kHz, stereo, PCM16,
  RMS dBFS StateFlow), `AudioConfigManager`, `AudioProcessorConfig`,
  `BluetoothAudioManager`, `AudioManager`.
- **Benchmarks**: `StorageBenchmark`.
- **Tests**: unit (`AudioConfigTest`, `CameraAppTest`, `EncodingTest`,
  `ImageReaderTest`, `PermissionTest`, `RawCameraTest`, `UiComponentTest`)
  + instrumented (`ExampleInstrumentedTest`, `CaptureIntegrationTest`,
  `Phase3BenchmarkTest`, `Phase3IntegrationTest`).
- **Docs**: `docs/` (ARCHITECTURE, CAMERA_CONTROL_GUIDE, SETUP,
  TROUBLESHOOTING, PHASE_2/3_IMPLEMENTATION).
- Community files: CONTRIBUTING, SECURITY, bug-report template, PR template.

### Known gaps (documented, not yet addressed)
- NEON SIMD demosaic = empty placeholder; compute-shader demosaic = gray stub.
- No CI workflow; tests only run locally.
- No LICENSE file.
- Committed debug artifacts (logs, screenshots, `.idea/`, `.vscode/`).

[1.0.0]: https://github.com/Arvind826688/RAWCAMPRO/releases/tag/v1.0.0