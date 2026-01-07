#include <arm_neon.h>
#include <cstdint>
#include "demosaic.hpp"
#include <android/log.h>

// optimization: Check if NEON is available at runtime if needed, 
// but most modern Android devices support it.

namespace RawProcessor {

    // Optimized Bilinear Demosaic using NEON
    // Processes 8 pixels at a time (uint16 -> uint8)
    void bilinearDemosaicNEON(
        const uint16_t* input, 
        uint8_t* output, 
        int width, 
        int height,
        int blackLevel,
        int whiteLevel
    ) {
        // Placeholder for full NEON Demosaic
        // __android_log_print(ANDROID_LOG_INFO, "SIMD", "NEON Demosaic called");
    }

    // Convert RGB (packed 8-bit) to YUV420 Semi-Planar (NV12)
    // NV12: Y Plane full res, UV Plane interleaved (U V U V) half res
    void rgbToYuv420NEON(
        const uint8_t* rgbInput,
        uint8_t* yuvOutput,
        int width,
        int height
    ) {
        // Y Plane stride = width
        // UV Plane stride = width (because 2 bytes per 2 pixels)
        
        uint8_t* yPtr = yuvOutput;
        uint8_t* uvPtr = yuvOutput + (width * height);
        
        // NEON implementation requires processing multiple pixels.
        // For simplicity in this phase, we use scalar C++ but structure it 
        // for easy vectorization or use basic intrinsics if convenient.
        
        // Coefficients (standard BT.601 or BT.709)
        // Y  =  0.299R + 0.587G + 0.114B
        // U  = -0.169R - 0.331G + 0.500B + 128
        // V  =  0.500R - 0.419G - 0.081B + 128
        
        // Scalar fallback for reliability, NEON TODO
        for (int j = 0; j < height; ++j) {
            for (int i = 0; i < width; ++i) {
                int rIdx = (j * width + i) * 3;
                int r = rgbInput[rIdx];
                int g = rgbInput[rIdx + 1];
                int b = rgbInput[rIdx + 2];
                
                // Y
                int yVal = (int)(0.299f * r + 0.587f * g + 0.114f * b);
                if (yVal < 0) yVal = 0; if (yVal > 255) yVal = 255;
                yPtr[j * width + i] = (uint8_t)yVal;
                
                // UV (Subsample 2x2)
                if ((j & 1) == 0 && (i & 1) == 0) {
                    int uVal = (int)(-0.169f * r - 0.331f * g + 0.500f * b) + 128;
                    int vVal = (int)(0.500f * r - 0.419f * g - 0.081f * b) + 128;
                    
                    if (uVal < 0) uVal = 0; if (uVal > 255) uVal = 255;
                    if (vVal < 0) vVal = 0; if (vVal > 255) vVal = 255;
                    
                    int uvIdx = (j / 2) * width + i;
                    uvPtr[uvIdx] = (uint8_t)uVal;
                    uvPtr[uvIdx + 1] = (uint8_t)vVal;
                }
            }
        }
    }

}
