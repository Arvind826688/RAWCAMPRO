#include <jni.h>
#include <string>
#include <android/log.h>
#include "demosaic.hpp"
#include "color_correction.hpp"

#define TAG "NativeCamera"

// Forward declaration for C++ namespaced function (must be outside extern "C")
namespace RawProcessor {
    void rgbToYuv420NEON(const uint8_t* rgbInput, uint8_t* yuvOutput, int width, int height);
}

extern "C" {
    
    JNIEXPORT void JNICALL
    Java_com_raw_camera_processing_NativeProcessor_demosaicFrame(
        JNIEnv* env,
        jobject thiz,
        jobject rawBuffer,      // ByteBuffer input (Direct)
        jobject rgbBuffer,      // ByteBuffer output (Direct)
        jint width,
        jint height,
        jint bayerPattern,
        jint blackLevel,
        jint whiteLevel
    ) {
        uint16_t* rawPtr = static_cast<uint16_t*>(env->GetDirectBufferAddress(rawBuffer));
        uint8_t* rgbPtr = static_cast<uint8_t*>(env->GetDirectBufferAddress(rgbBuffer));
        
        if (rawPtr == nullptr || rgbPtr == nullptr) {
            __android_log_print(ANDROID_LOG_ERROR, TAG, "Buffers are not direct byte buffers!");
            return;
        }
        
        RawProcessor::DemosaicProcessor processor(width, height,
            static_cast<RawProcessor::BayerPattern>(bayerPattern));
            
        processor.process(rawPtr, rgbPtr, blackLevel, whiteLevel);
    }
    
    JNIEXPORT void JNICALL
    Java_com_raw_camera_processing_NativeProcessor_applyColorCorrectionNative(
        JNIEnv* env,
        jobject thiz,
        jobject rgbBuffer,
        jint pixelCount,
        jfloat redGain,
        jfloat greenGain,
        jfloat blueGain,
        jfloat brightness,
        jint gammaMode
    ) {
        uint8_t* rgbPtr = static_cast<uint8_t*>(env->GetDirectBufferAddress(rgbBuffer));
         if (rgbPtr == nullptr) {
            __android_log_print(ANDROID_LOG_ERROR, TAG, "Buffers are not direct byte buffers!");
            return;
        }
        
        RawProcessor::ColorCorrector corrector;
        corrector.setWhiteBalance({redGain, greenGain, blueGain});
        corrector.setBrightness(brightness);
        corrector.setGammaMode(static_cast<RawProcessor::GammaMode>(gammaMode));
        
        corrector.process(rgbPtr, pixelCount);
    }
    
    JNIEXPORT void JNICALL
    Java_com_raw_camera_processing_NativeProcessor_convertRgbToYuv420Native(
        JNIEnv* env,
        jobject thiz,
        jobject rgbBuffer,
        jobject yuvBuffer,
        jint width,
        jint height
    ) {
        uint8_t* rgbPtr = static_cast<uint8_t*>(env->GetDirectBufferAddress(rgbBuffer));
        uint8_t* yuvPtr = static_cast<uint8_t*>(env->GetDirectBufferAddress(yuvBuffer));
        
        if (rgbPtr == nullptr || yuvPtr == nullptr) {
            __android_log_print(ANDROID_LOG_ERROR, TAG, "Buffers are not direct byte buffers for YUV!");
            return;
        }
        
        RawProcessor::rgbToYuv420NEON(rgbPtr, yuvPtr, width, height);
    }

    JNIEXPORT void JNICALL
    Java_com_raw_camera_processing_NativeProcessor_initProcessor(JNIEnv* env, jobject thiz) {
         __android_log_print(ANDROID_LOG_INFO, TAG, "Native Processor Initialized");
    }

}