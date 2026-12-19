# Spec — Engine (spec-engine)

The photographic engine: capture sessions, processing pipeline, and the
honest status of the acceleration paths.

## 1. Capture engine (`capture/`)

`CaptureSessionManager` (the orchestrator):

| Concern | Mechanism |
|---|---|
| Session creation | suspendable (`suspendCancellableCoroutine`), `SessionConfiguration` with surface set |
| Surfaces | preview, JPEG, video, RAW (`RAW_SENSOR`), per-surface config |
| Capture actions | via background `Handler`, capture callbacks |
| `CaptureConfig` | targetResolution, frameRate, ISO, exposureTime, colorTemperature, focusMode, AE metering areas, rawFormat |

Supporting engines (implemented, traced):

| Engine | Role |
|---|---|
| `BurstCaptureEngine` | multi-frame burst |
| `BracketingManager` | exposure bracketing sequence |
| `FocusBracketingManager` | focus stacking sequence |
| `HDRCaptureController` + `HDRMetadataHandler` | HDR frames + per-frame metadata |
| `ExposureController` / `WhiteBalanceController` | manual exposure ISO/gain + WB temp/gains |
| `ImageReaderHandler` | RAW/JPEG reader callbacks into buffers |
| `RawFrameBufferPool` | direct-buffer reuse (avoids per-frame allocation) |
| `DualPipeline` | preview+raw concurrent path |
| `FrameTimestampSynchronizer` | timestamp alignment across streams |
| `GyroLogger` | gyro samples correlated to frames |
| `LensManager` / `LensSwitcher` | multi-lens selection |

## 2. Native processing engine (`cpp/`)

- **Demosaic (`demosaic.cpp`)**: bilinear interpolation by CFA position;
  black-level subtraction; white-level normalization; boundary clamping;
  per-call timing stats (ms + pixels). All four Bayer patterns.
- **Color correction (`color_correction.cpp`)**: WB gains, gamma modes,
  brightness, applied per pixel over the RGB buffer.
- **Writer (`io/native_writer.cpp`)**: looped `write()` until complete or
  error; `fsync` on close; documented fd-ownership (detached FD closed in
  C++); fadvise design comments for sequential I/O.
- **JNI (`native-lib.cpp`, `native_camera.cpp`)**: direct-buffer access with
  null-guards; three exported natives: demosaicFrame,
  applyColorCorrectionNative, convertRgbToYuv420Native; camera2ndk +
  mediandk linked for native session APIs.

## 3. Software IP pipeline (`processing/`)

`ISPPipeline` (sequential) / `ThreadedISPPipeline` (coroutine-threaded),
`GpuIspProcessor` (shader-backed), `NativeProcessor` (JNI facade),
`ProxyEncoder` (proxy-encode scaffolding), `PanoramaEngine`,
`ImageFusionEngine` (fusion for bracketing), `DirectLogProcessor`,
`HistogramCalculator`, `TimestampAdjuster`.

## 4. SIMD status — the correction (honest)

`simd_processing.cpp`:

- `bilinearDemosaicNEON` (`arm_neon.h`) — **empty placeholder body**; a
  comment says "Placeholder for full NEON Demosaic". No pixels processed.
- `rgbToYuv420NEON` — **scalar float loop** labeled "NEON TODO"; correct
  BT.601 math, but no NEON intrinsics.

The README's original "SIMD processing" capability claim is therefore
**not** implemented — [plan.md](plan.md) §3 marks it Planned; roadmap §1
specifies the implementation (intrinsics, golden-vs-scalar equivalence,
benchmark via `Phase3BenchmarkTest`).

## 5. GLSL status — the second correction

`assets/shaders/demosaic.comp` (310 es, 16×16 local size, r16ui → rgba16f)
contains the full design (Bayer pattern uniform, neighbor logic described in
comments) but the executable body **falls back to gray** (`rgb = vec3(cVal)`)
as a compile check. `false_color.frag` and `hot_pixel_shader.frag` are
functional fragment shaders.

## 6. Audio engine

`AudioEngine`: AudioRecord lifecycle (start/stop on a coroutine scope),
48 kHz stereo PCM16, min-buffer×2, RMS dBFS computed in-kotlin and exposed
as `StateFlow`, `AudioManager` + `BluetoothAudioManager` route capture;
`AudioProcessorConfig` carries DSP knobs.

## 7. Complexity & limitations

| Path | Note |
|---|---|
| Scalar demosaic | O(W×H) full pass per frame — slow for 24MP; NEON target ≈ 8 px/lane |
| RAW+preview dual pipeline | surface count constrained by Camera2 limits |
| Native correctness | verified only by unit tests of Kotlin + compile; pixel-golden tests planned |