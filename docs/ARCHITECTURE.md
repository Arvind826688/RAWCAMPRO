# RAWCAMPRO Architecture (Phase 1)

## Overview
RAWCAMPRO is a high-performance Android application designed for capturing RAW video and images. It leverages the Android Camera2 API for capture and a native C++ layer for high-efficiency processing.

## Components

### 1. Application Layer (Kotlin)
- **MainActivity**: Entry point. Handles permission requests and navigation.
- **CameraPreviewActivity**: Hosts the `TextureView` for camera preview and displays device capabilities.
- **PermissionHandler**: Encapsulates runtime permission logic for Camera and Storage.

### 2. Camera Core (Kotlin)
- **CameraManager**: Wrapper around `android.hardware.camera2`. Responsible for:
    - Enumerating cameras.
    - Identifying RAW-capable sensors (`REQUEST_AVAILABLE_CAPABILITIES_RAW`).
    - *Future*: Managing capture sessions and streams.
- **ImageReaderHandler**: Manages `ImageReader` instances specifically configured for `ImageFormat.RAW_SENSOR`. Handles the frame queue.

### 3. Native Layer (C++)
- **JNI Interface** (`native_camera.cpp`): Bridge between Kotlin and C++.
- **RawProcessor** (`raw_processor.hpp`): Core class for image processing algorithms.
- **Demosaic** (`demosaic.cpp`): Skeleton for future RAW-to-RGB conversion (Debayering).

## Data Flow (Planned)
1. `CameraManager` configures a capture session with a Surface from `ImageReaderHandler`.
2. RAW buffers are acquired in Kotlin via `ImageReader.OnImageAvailableListener`.
3. Buffers are passed to the Native Layer via JNI for processing (De-noising, Demosaicing, Encoding).
4. Processed frames are rendered or saved.

## Build System
- **Gradle**: Manages Android dependencies (CameraX, Coroutines) and NDK integration.
- **CMake**: Builds the shared library `libraw_processor.so` with C++17 support.