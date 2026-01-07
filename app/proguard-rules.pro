# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in 'proguard-rules.pro' used by modules that include this module.

# Keep CameraX
-keep class androidx.camera.** { *; }

# Keep RawCam storage/metadata classes used by reflection or serialization
-keep class com.raw.camera.capture.Metadata { *; }
-keep class com.raw.camera.storage.** { *; }
-keep class com.raw.camera.hdr.HDRProfile { *; }

# Keep Native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.CoroutineExceptionHandler {
    <init>(...);
}

# Keep Media3
-keep class androidx.media3.** { *; }