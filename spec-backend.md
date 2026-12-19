# Spec — Backend Services & Interfaces (spec-backend)

Modules, build configuration, and the JNI surface.

## 1. Gradle structure (version catalog `gradle/libs.versions.toml`)

| Key | Value |
|---|---|
| AGP | 8.5.0 |
| Kotlin | 1.9.23 |
| compileSdk / targetSdk / minSdk | 35 / 35 / 30 |
| NDK | 26.3.11579264 |
| Java | 11 (compileOptions) + JVM 11 target |
| ABIs | arm64-v8a, armeabi-v7a |
| versionName / code | 1.0.0 / 1 |

Key libraries: androidx.camera camera2+core 1.3.1, lifecycle 2.8.0,
coroutines 1.7.3, DataStore 1.0.0, media3 (ExoPlayer) 1.2.0,
ExifInterface 1.3.7, LeakCanary 2.12 (debug), Material 1.11.0,
appcompat/constraintlayout.

## 2. Native build (CMake 3.22.1)

| Aspect | Detail |
|---|---|
| Shared lib | `raw_processor` |
| Sources | native_camera.cpp, demosaic.cpp, color_correction.cpp, simd_processing.cpp |
| Links | android, log, camera2ndk, mediandk |
| Flags (debug) | `-std=c++17 -g -O0 -fexceptions` |
| Flags (release) | `-std=c++17 -O3 -march=armv8-a` |
| Per-ABI NEON | arm64-v8a `-march=armv8-a+fp+simd`; armeabi-v7a `-mfpu=neon -mfloat-abi=softfp`; plus `-ffast-math` |

## 3. Manifest surface

Permissions: CAMERA, RECORD_AUDIO, READ/WRITE_EXTERNAL_STORAGE (legacy
request), BLUETOOTH, BLUETOOTH_CONNECT. Features: camera, autofocus.
Activities: MainActivity (launcher), CameraPreviewActivity (portrait).

## 4. JNI interface (`NativeProcessor.kt` facade + `native-lib.cpp`)

| Native method | Buffer contract |
|---|---|
| `initProcessor()` | setup hook |
| `demosaicFrame(rawBuffer, rgbBuffer, w, h, pattern, black, white)` | direct ByteBuffers; nullable-guarded |
| `applyColorCorrectionNative(rgbBuffer, pixels, rGain, gGain, bGain, brightness, gamma)` | in-place RGB |
| `convertRgbToYuv420Native(rgbBuffer, yuvBuffer, w, h)` | NV21/Y plane + interleaved VU |

## 5. Services & entry points

| Entry | Role |
|---|---|
| `RawCamApplication` | application init (LeakCanary debug) |
| `MainActivity` / `CameraPreviewActivity` | UI host |
| `NativeProcessor` | JNI facade |
| `DngExporter` / `NativeWriter` (JNI) | file output |
| `AudioEngine` | audio capture service |

## 6. Build & CI

| Command | Purpose |
|---|---|
| `./gradlew assembleDebug` | local build |
| `./gradlew test` | unit tests |
| `./gradlew assembleAndroidTest` | instrumented APK |
| `./gradlew assembleRelease` | release (unsigned) |

No CI workflow exists (roadmap §4 adds one) — [spec-ci.md](spec-ci.md).

## 7. Configuration surface

| Knob | Where |
|---|---|
| Camera session config | `CaptureSessionManager.CaptureConfig` |
| Processing choice | ISP pipeline selection (planned) |
| Audio DSP | `AudioProcessorConfig` |
| App prefs | DataStore |

## 8. Observability

`Log` (Kotlin) + `__android_log_print` (native); LeakCanary for memory
leaks (debug); benchmark + timing stats from `DemosaicProcessor` and
`StorageBenchmark`.