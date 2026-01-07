cmake_minimum_required(VERSION 3.22.1)

project(raw_processor)

add_library(raw_processor SHARED
    jni/native_camera.cpp
    processing/demosaic.cpp
    processing/color_correction.cpp
    processing/simd_processing.cpp
)

find_library(log-lib log)
find_library(camera2ndk-lib camera2ndk)
find_library(mediandk-lib mediandk)

target_include_directories(raw_processor PRIVATE include)

# Enable NEON - architecture-specific flags
if(CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a")
    target_compile_options(raw_processor PRIVATE
        -march=armv8-a+fp+simd
        -O3
        -ffast-math
    )
elseif(CMAKE_ANDROID_ARCH_ABI STREQUAL "armeabi-v7a")
    target_compile_options(raw_processor PRIVATE
        -mfpu=neon
        -mfloat-abi=softfp
        -O3
        -ffast-math
    )
else()
    target_compile_options(raw_processor PRIVATE
        -O3
        -ffast-math
    )
endif()

target_link_libraries(raw_processor
    android
    ${log-lib}
    ${camera2ndk-lib}
    ${mediandk-lib})