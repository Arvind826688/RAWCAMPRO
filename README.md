# RAWCAMPRO

An Android RAW camera application built with Kotlin and C++17 (Android NDK) featuring custom compute/fragment shaders, SIMD processing, burst capture, and audio recording.

**Status:** In Progress (Android Kotlin + NDK C++17 codebase with integration and benchmark tests)

## Key Capabilities (Verified in Source)

- **Camera & Capture Pipeline** (`capture/CaptureSessionManager.kt`, `capture/BurstCaptureEngine.kt`, `capture/BracketingManager.kt`): Multi-frame burst capture and exposure bracketing.
- **Native C++17 / SIMD Processing** (`app/src/main/cpp/`): `demosaic.cpp`, `color_correction.cpp`, `simd_processing.cpp`, `native_writer.cpp`, and `native_camera.cpp` via JNI.
- **GPU Shaders** (`app/src/main/assets/shaders/`): `demosaic.comp`, `false_color.frag`, and `hot_pixel_shader.frag`.
- **Audio Engine** (`audio/AudioEngine.kt`, `audio/AudioConfigManager.kt`, `audio/BluetoothAudioManager.kt`): Configurable audio capture and Bluetooth audio routing.
- **Tests & Benchmarks** (`app/src/androidTest/`): `CaptureIntegrationTest.kt`, `Phase3BenchmarkTest.kt`, and `StorageBenchmark.kt`.

## Architecture

```mermaid
flowchart TD
    UI["Kotlin UI (MainActivity, RawCamApplication)"] --> Capture["Capture Layer (CaptureSessionManager, BurstCaptureEngine, BracketingManager)"]
    Capture --> JNI["JNI Bridge (native-lib.cpp, native_camera.cpp)"]
    JNI --> CPP["C++17 Native Processing (demosaic, color_correction, simd_processing, native_writer)"]
    Capture --> Shaders["GLSL Shaders (demosaic.comp, false_color.frag, hot_pixel_shader.frag)"]
    UI --> Audio["Audio Layer (AudioEngine, BluetoothAudioManager)"]
```

## Quick Start

### Prerequisites
- Android Studio (Android SDK 35, NDK `26.3.11579264`, CMake `3.22.1`)

### Build
```bash
./gradlew assembleDebug
```

## Tech Stack
- Kotlin, Android SDK 35 (minSdk 30), C++17, Android NDK, CMake, GLSL Shaders, JNI.

## License
No license file is currently present in this repository.