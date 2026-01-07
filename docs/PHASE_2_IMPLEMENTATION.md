# Phase 2 Implementation Architecture

## Overview
Phase 2 implements the "Camera Capture Engine," responsible for interfacing with the Android Camera2 API, managing capture sessions, and acquiring RAW frame data with high fidelity.

## Core Components

### 1. CaptureSessionManager
- **Role**: Manages the Camera2 `CameraCaptureSession`.
- **Key Responsibility**: configuring the camera pipeline for RAW_SENSOR output with zero post-processing.
- **Thread Safety**: Uses suspending functions for async operations.

### 2. ImageReaderHandler & Metadata
- **Role**: Wraps `ImageReader` configured for `ImageFormat.RAW_SENSOR`.
- **Sync**: Maintains a `ConcurrentHashMap` of timestamp-to-metadata to correlation.
- **Output**: Produces `RawFrameData` objects containing both the `Image` buffer and its `CaptureMetadata` (ISO, Exposure, etc.).

### 3. RawFrameBufferPool (Ring Buffer)
- **Role**: Zero-allocation memory management.
- **Architecture**:
  - Fixed-size pool of `ByteArray` buffers.
  - `LinkedBlockingDeque` for thread-safe acquisition/release.
  - Prevents GC pauses (jank) during recording.

### 4. FrameTimestampSynchronizer
- **Role**: Jitter analysis and frame timing validation.
- **Metrics**: Calculates average frame time, variance, and standard deviation to detect dropped frames.

## Data Flow
1. **Request**: UI requests capture start -> `CaptureSessionManager`.
2. **Config**: Camera configured with `TEMPLATE_PREVIEW` but `CONTROL_AE_MODE_OFF`.
3. **Capture**: Frames arrive at `ImageReader`.
4. **Sync**: `ImageReaderHandler` matches frame timestamp with stored metadata.
5. **Buffering**: Implementation prepares to copy data into `RawFrameBufferPool` (Phase 3 connection).

## State Management
- `CaptureController` maintains the state: `IDLE` -> `CAMERA_OPENED` -> `PREVIEW_RUNNING` -> `CAPTURING`.
