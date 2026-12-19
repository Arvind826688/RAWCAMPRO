# Spec — Data (spec-data)

The photographic data flow: RAW sensor bytes → processing buffers → DNG/
JPEG, plus the file/format contracts.

## 1. Capture data path

```
Camera2 RAW_SENSOR → ImageReader (RAW)   → RawFrameBufferPool
   ├── JPEG surface  → Encoder → file/pipe
   ├── video surface → (preview / proxy-encoder scaffolding)
   └── NativeProcessor JNI → direct ByteBuffers (GetDirectBufferAddress)
         ├── demosaic (uint16 → uint8 RGB)
         ├── color correction (WB gains, gamma, brightness)
         └── rgbToYuv420 → NV21 frames
```

- RAW format: `ImageFormat.RAW_SENSOR` (16-bit Bayer mosaic).
- Buffers: `RawFrameBufferPool` shared direct buffers; JNI treats them via
  `GetDirectBufferAddress`.
- Frame discipline: `FrameTimestampSynchronizer` aligns timestamps across
  streams; `GyroLogger` records gyro samples with frame timestamps.

## 2. Processing contracts (native)

| Function | Input | Output | Status |
|---|---|---|---|
| `DemosaicProcessor::process` | uint16 RAW + black/white level | uint8 RGB (3ch) | Implemented |
| `ColorCorrector::process` | uint8 RGB + gains/gamma/brightness | uint8 RGB | Implemented |
| `bilinearDemosaicNEON` | uint16 → uint8 | (aspiration) | **Placeholder** |
| `rgbToYuv420NEON` / NV21 | uint8 RGB | Y + VU planes | Scalar fallback; NEON TODO |

Bayer patterns supported by the demosaic: RGGB/GRBG/GBRG/BGGR (param).

## 3. DNG & image files (`storage/`, `cpp/io/`)

| Aspect | Detail |
|---|---|
| DNG | `DngExporter.kt` (Kotlin) writes DNG from RAW + metadata; `NativeWriter` (C++) does fd-based writes with `fsync`, designed fadvise, Java-detached-fd ownership |
| JPEG | capture path via JPEG surface |
| Filenames/timestamps | frame timestamps as the ordering key |

## 4. Shaders & LUT data

| Asset | Role |
|---|---|
| `demosaic.comp` | GPU compute demosaic (stub) — r16ui in, rgba16f out |
| `false_color.frag` / `hot_pixel_shader.frag` | post-processing fragments |
| `color/lut/*.kt` | CUBE/3D LUT parsing + library management for grading |

## 5. Audio data

`AudioEngine`: AudioRecord 48 kHz, stereo, PCM16; RMS amplitude in dBFS
exposed as a `StateFlow<Double>`; optional unprocessed source; Bluetooth
routing via `BluetoothAudioManager`.

## 6. Persistence summary

| Kind | Mechanism |
|---|---|
| App prefs | DataStore (preferences) |
| Photos | DNG/JPEG files via DngExporter/native writer |
| Debug | committed stray logs only (roadmap §4 removes) |