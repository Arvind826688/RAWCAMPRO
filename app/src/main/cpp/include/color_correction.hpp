#pragma once
#include <cstdint>
#include <vector>
#include <cmath>

namespace RawProcessor {

    struct WhiteBalanceGains {
        float red;
        float green;
        float blue;
    };

    enum class GammaMode {
        LINEAR = 0,
        SRGB = 1,
        REC709 = 2
    };

    class ColorCorrector {
    public:
        ColorCorrector();
        ~ColorCorrector();

        // Process RGB buffer in-place
        void process(
            uint8_t* rgbData,
            int pixelCount
        );

        void setWhiteBalance(const WhiteBalanceGains& gains);
        void setGammaMode(GammaMode mode);
        void setBrightness(float brightness); // -1.0 to 1.0

    private:
        WhiteBalanceGains currentGains_;
        GammaMode gammaMode_;
        float brightness_;
        
        std::vector<uint8_t> gammaLUT_;
        bool lutDirty_;

        void buildGammaLUT();
    };

} // namespace RawProcessor
