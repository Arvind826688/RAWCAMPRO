# RAWCAMPRO Setup Guide

## Prerequisites
- **Android Studio**: Koala or newer recommended.
- **JDK**: 17 or newer (Gradle uses embedded JDK).
- **NDK**: Version `26.3.11579264` (Configured in `app/build.gradle.kts`).
- **CMake**: Version `3.22.1` or newer.

## Building the Project
1. Open the project in Android Studio.
2. Allow Gradle to sync. Ensure all dependencies are downloaded.
3. Build the project:
   ```bash
   ./gradlew clean build
   ```

## Running the App
1. Connect a physical Android device (Android 11 / API 30+ recommended).
2. Enable "USB Debugging" on the device.
3. Run `MainActivity` from Android Studio.
4. Grant Camera permissions when prompted.

## Troubleshooting
- **NDK Not Found**: Ensure you have the specific NDK version installed via SDK Manager > SDK Tools > NDK (Side-by-side).
- **C++ Compilation Errors**: Check `app/build/intermediates/cxx` for detailed logs.
- **No RAW Camera Found**: Use a flagship device (Pixel 6+, Galaxy S series) that supports `REQUEST_AVAILABLE_CAPABILITIES_RAW`.