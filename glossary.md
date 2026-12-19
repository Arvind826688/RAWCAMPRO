# Glossary

Terms as used in this project's documentation.

## Capture

**Camera2** — the Android camera API this app uses (sessions, RAW_SENSOR).

**RAW_SENSOR** — ImageFormat for unprocessed 16-bit Bayer sensor data.

**Capture session** — a `CameraCaptureSession` binding cameras to output
surfaces (preview/JPEG/video/RAW).

**RAW / JPEG / preview surfaces** — the four output types
(`activeRawSurface`, `activeJpegSurface`, …).

**Burst capture** — multiple frames in quick succession
(`BurstCaptureEngine`).

**Bracketing** — exposure or focus stepped series
(`BracketingManager`, `FocusBracketingManager`).

**HDR + metadata** — exposure-bracketed frames with per-frame metadata
(`HDRCaptureController`, `HDRMetadataHandler`).

**DualPipeline** — concurrent preview+RAW processing path.

**FrameTimestampSynchronizer / GyroLogger** — cross-stream time alignment
and gyro correlation.

**RawFrameBufferPool** — reusable direct-ByteBuffer pool.

**LensManager / LensSwitcher** — multi-lens selection.

## Processing (native)

**Demosaic** — reconstructing RGB from a Bayer CFA mosaic; bilinear here
(scalar, implemented).

**CFA / Bayer pattern** — RGGB/GRBG/GBRG/BGGR color filter arrangement.

**Black level / white level** — sensor normalization bounds.

**Color correction** — WB gains, gamma, brightness (`color_correction.cpp`).

**NEON / SIMD** — ARM vectorization (`simd_processing.cpp` — **placeholders**).

**Compute shader** — GLSL `demosaic.comp` (**gray-fallback stub**).

**JNI** — Java/Native bridge (`native-lib.cpp`, `native_camera.cpp`).

**Direct ByteBuffer** — JNI zero-copy buffer contract
(`GetDirectBufferAddress`).

**NV21 / YUV420** — converted video-pixel format (scalar, implemented).

## Output & utility

**DNG** — Adobe-compatible RAW file format (`DngExporter` + `NativeWriter`).

**NativeWriter** — fd-based writer with `fsync` and documented fd
ownership.

**LUT / CUBE** — 3D color lookup table + parser (`color/lut/`).

**ISP pipeline** — the Kotlin processing chain (`ISPPipeline`,
`ThreadedISPPipeline`, `GpuIspProcessor`).

**ProxyEncoder** — video-product scaffolding (out of scope).

## Audio

**AudioRecord** — Android audio capture API (48 kHz, stereo, PCM16).

**dBFS** — decibels relative to full scale; `AudioEngine.amplitudeDb`.

**Bluetooth routing** — `BluetoothAudioManager`.

## Process & status

**Traced** — verified in source during this restoration.

**Planned** — designed but not implemented (SIMD, GPU demosaic, CI).

**Stub/gray fallback** — compile-check bodies (demosaic.comp).

**CI** — continuous integration; none exists yet ([spec-ci.md](spec-ci.md)).

**ADR** — architecture decision record ([decisions.md](decisions.md)).