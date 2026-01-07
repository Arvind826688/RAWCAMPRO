# Troubleshooting Guide

## Common Issues

### 1. No RAW Camera Found
- **Symptom**: Toast message "No RAW capable camera found".
- **Cause**: Device does not support `REQUEST_AVAILABLE_CAPABILITIES_RAW`.
- **Solution**: Use a supported device (Pixel 6+, S22 Ultra, etc.).

### 2. Preview is Black
- **Symptom**: UI loads but TextureView is black.
- **Cause**:
  - Permissions denied.
  - Surface not valid yet.
  - Exposure time too low.
- **Solution**: Check Logcat for "Camera access permission". Increase exposure time.

### 3. Jitter / Dropped Frames
- **Symptom**: FPS counter fluctuates >5%.
- **Cause**: Main thread blocking or GC pauses.
- **Solution**: Ensure `RawFrameBufferPool` is being used correctly (Phase 3). Avoid allocations in the critical path.

### 4. Camera Error 3 (ERROR_MAX_CAMERAS_IN_USE)
- **Symptom**: Camera fails to open.
- **Cause**: Another app (Flashlight, Face Unlock) is using the camera.
- **Solution**: Close background, force stop other camera apps.
