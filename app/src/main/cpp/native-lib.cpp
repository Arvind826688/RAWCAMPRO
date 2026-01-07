#include <jni.h>
#include <string>
#include <android/log.h>
#include "demosaic.hpp"
#include "color_correction.hpp"

#define TAG "NativeProcessorJNI"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT void JNICALL
Java_com_raw_camera_processing_NativeProcessor_initProcessor(
        JNIEnv* env,
        jobject /* this */) {
    LOGD("NativeProcessor initialized");
    // Setup SIMD or global resources if needed
}

JNIEXPORT void JNICALL
Java_com_raw_camera_processing_NativeProcessor_demosaicFrame(
        JNIEnv* env,
        jobject /* this */,
        jobject rawBuffer,
        jobject rgbBuffer,
        jint width,
        jint height,
        jint patternCode,
        jint blackLevel,
        jint whiteLevel) {

    uint16_t* rawPtr = (uint16_t*)env->GetDirectBufferAddress(rawBuffer);
    uint8_t* rgbPtr = (uint8_t*)env->GetDirectBufferAddress(rgbBuffer);

    if (rawPtr == nullptr || rgbPtr == nullptr) {
        LOGE("Buffer address is null");
        return;
    }

    RawProcessor::BayerPattern pattern = static_cast<RawProcessor::BayerPattern>(patternCode);
    
    // Instantiate processor (Stack allocated for now, could be persistent)
    RawProcessor::DemosaicProcessor processor(width, height, pattern);
    processor.process(rawPtr, rgbPtr, blackLevel, whiteLevel);
}

JNIEXPORT void JNICALL
Java_com_raw_camera_processing_NativeProcessor_applyColorCorrectionNative(
        JNIEnv* env,
        jobject /* this */,
        jobject rgbBuffer,
        jint pixelCount,
        jfloat redGain,
        jfloat greenGain,
        jfloat blueGain,
        jfloat brightness,
        jint gammaModeInt) {

    uint8_t* rgbPtr = (uint8_t*)env->GetDirectBufferAddress(rgbBuffer);
    if (!rgbPtr) return;

    RawProcessor::ColorCorrector corrector;
    
    // Set gains
    RawProcessor::WhiteBalanceGains gains = {redGain, greenGain, blueGain};
    corrector.setWhiteBalance(gains);
    
    // Set Gamma
    RawProcessor::GammaMode gammaMode = static_cast<RawProcessor::GammaMode>(gammaModeInt);
    corrector.setGammaMode(gammaMode);
    
    // Set Brightness
    corrector.setBrightness(brightness);

    // Process
    corrector.process(rgbPtr, pixelCount);
}

JNIEXPORT void JNICALL
Java_com_raw_camera_processing_NativeProcessor_convertRgbToYuv420Native(
        JNIEnv* env,
        jobject /* this */,
        jobject rgbBuffer,
        jobject yuvBuffer,
        jint width,
        jint height) {

    uint8_t* rgbPtr = (uint8_t*)env->GetDirectBufferAddress(rgbBuffer);
    uint8_t* yuvPtr = (uint8_t*)env->GetDirectBufferAddress(yuvBuffer);
    
    if (!rgbPtr || !yuvPtr) return;

    // Simple implementation of RGB -> NV21 / YUV420
    // Y = 0.299R + 0.587G + 0.114B
    
    int frameSize = width * height;
    int yIndex = 0;
    int uvIndex = frameSize;
    
    for (int j = 0; j < height; j++) {
        for (int i = 0; i < width; i++) {
            int r = rgbPtr[(j * width + i) * 3];
            int g = rgbPtr[(j * width + i) * 3 + 1];
            int b = rgbPtr[(j * width + i) * 3 + 2];

            // Y
            int y = ( ( 66 * r + 129 * g +  25 * b + 128) >> 8) +  16;
            yuvPtr[yIndex++] = (uint8_t)((y < 0) ? 0 : ((y > 255) ? 255 : y));

            // UV (Subsampled)
            if (j % 2 == 0 && i % 2 == 0) {
                int u = ( ( -38 * r -  74 * g + 112 * b + 128) >> 8) + 128;
                int v = ( ( 112 * r -  94 * g -  18 * b + 128) >> 8) + 128;
                
                // NV21: V then U
                yuvPtr[uvIndex++] = (uint8_t)((v < 0) ? 0 : ((v > 255) ? 255 : v));
                yuvPtr[uvIndex++] = (uint8_t)((u < 0) ? 0 : ((u > 255) ? 255 : u));
            }
        }
    }
}

}