# Phase 3 Implementation: Processing & Encoding

## Architecture
The Phase 3 processing engine consists of a pipeline that transforms RAW sensor data into HEVC compressed video.

### 1. Demosaicing (C++)
- **File**: `demosaic.cpp`
- **Logic**: Bilinear interpolation based on Bayer pattern metadata.
- **Optimization**: NEON SIMD structure in `simd_processing.cpp`.

### 2. Color Correction (C++)
- **File**: `color_correction.cpp`
- **Stages**:
  - White Balance (Gains)
  - Brightness/Contrast
  - Gamma Correction (LUT based sRGB)

### 3. Encoding (Kotlin/MediaCodec)
- **File**: `MediaCodecManager.kt`
- **Codec**: `video/hevc` (H.265)
- **Profile**: Main / Main 10 (device dependent)
- **Input**: NV12 (YUV420SemiPlanar) converted from RGB using NEON.

### 4. Pipeline & Threading
- **File**: `EncodingPipeline.kt`, `ThreadedISPPipeline.kt`
- **Threads**:
  - `EncodingWorker`: Background thread for orchestrating capture -> ISP -> Encode.
  - `ThreadPool`: Used by `ThreadedISPPipeline` for heavy ISP tasks.

## Performance
- **Profiling**: `PerformanceProfiler` singleton tracks latencies for "ISP", "YUV_CNV", and "ENCODE" stages.
- **YUV Conversion**: Critical path optimization moved to Native `convertRgbToYuv420`.

## Integration
- **Inputs**: `ImageReaderHandler.RawFrameData` (from Phase 2).
- **Outputs**: MP4 files with XMP metadata (`ContainerWriter.kt`).

## Usage
Initialize `CaptureAndEncodeController` (to be connected in Phase 4 UI) and call `startCapture()`.
