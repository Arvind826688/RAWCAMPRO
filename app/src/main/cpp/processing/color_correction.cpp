#include "color_correction.hpp"
#include <algorithm>
#include <cmath>

namespace RawProcessor {

    ColorCorrector::ColorCorrector() 
        : currentGains_{1.0f, 1.0f, 1.0f}, 
          gammaMode_(GammaMode::SRGB), 
          brightness_(0.0f),
          lutDirty_(true) {
        gammaLUT_.resize(256);
        buildGammaLUT();
    }

    ColorCorrector::~ColorCorrector() {
    }

    void ColorCorrector::setWhiteBalance(const WhiteBalanceGains& gains) {
        currentGains_ = gains;
    }

    void ColorCorrector::setGammaMode(GammaMode mode) {
        if (gammaMode_ != mode) {
            gammaMode_ = mode;
            lutDirty_ = true;
        }
    }
    
    void ColorCorrector::setBrightness(float brightness) {
         brightness_ = std::max(-1.0f, std::min(1.0f, brightness));
    }

    void ColorCorrector::buildGammaLUT() {
        for (int i = 0; i < 256; ++i) {
            float normalized = i / 255.0f;
            float corrected = normalized;

            if (gammaMode_ == GammaMode::SRGB) {
                if (normalized <= 0.0031308f) {
                    corrected = 12.92f * normalized;
                } else {
                    corrected = 1.055f * std::pow(normalized, 1.0f / 2.4f) - 0.055f;
                }
            } else if (gammaMode_ == GammaMode::REC709) {
                 if (normalized < 0.018f) {
                     corrected = 4.5f * normalized;
                 } else {
                     corrected = 1.099f * std::pow(normalized, 0.45f) - 0.099f;
                 }
            }
            
            // Clamp
            corrected = std::max(0.0f, std::min(1.0f, corrected));
            gammaLUT_[i] = static_cast<uint8_t>(corrected * 255.0f + 0.5f);
        }
        lutDirty_ = false;
    }

    void ColorCorrector::process(uint8_t* rgbData, int pixelCount) {
        if (lutDirty_) {
            buildGammaLUT();
        }

        // Apply gains + brightness + gamma
        // Simple scalar implementation (Phase 3 Day 2)
        // Optimization: Day 8 (NEON)
        
        // Brightness offset in pixel values (approx)
        int brightnessOffset = static_cast<int>(brightness_ * 255.0f);

        for (int i = 0; i < pixelCount; ++i) {
            int rIdx = i * 3;
            int gIdx = rIdx + 1;
            int bIdx = rIdx + 2;

            // 1. White Balance
            float r = rgbData[rIdx] * currentGains_.red;
            float g = rgbData[gIdx] * currentGains_.green;
            float b = rgbData[bIdx] * currentGains_.blue;

            // 2. Brightness
            int ri = static_cast<int>(r) + brightnessOffset;
            int gi = static_cast<int>(g) + brightnessOffset;
            int bi = static_cast<int>(b) + brightnessOffset;

            // Clamp pre-gamma
            ri = std::max(0, std::min(255, ri));
            gi = std::max(0, std::min(255, gi));
            bi = std::max(0, std::min(255, bi));

            // 3. Gamma Correction (LUT)
            rgbData[rIdx] = gammaLUT_[ri];
            rgbData[gIdx] = gammaLUT_[gi];
            rgbData[bIdx] = gammaLUT_[bi];
        }
    }

} // namespace RawProcessor
