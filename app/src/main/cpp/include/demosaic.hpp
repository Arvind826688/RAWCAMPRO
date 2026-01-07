#pragma once
#include <cstdint>
#include <vector>

namespace RawProcessor {

    enum class BayerPattern {
        RGGB = 0,
        GRBG = 1,
        GBRG = 2,
        BGGR = 3
    };

    class DemosaicProcessor {
    public:
        DemosaicProcessor(int width, int height, BayerPattern pattern);
        ~DemosaicProcessor();

        // Process single frame
        // blackLevel: sensor black level (e.g., 64)
        // whiteLevel: sensor white level (e.g., 1023 or 4095)
        void process(
            const uint16_t* rawInput,
            uint8_t* rgbOutput,
            int blackLevel,
            int whiteLevel
        );

        struct Stats {
            float processingTimeMs;
            int pixelsProcessed;
        };
        Stats getLastStats() const;

    private:
        int width_;
        int height_;
        BayerPattern pattern_;
        Stats lastStats_;
    };

} // namespace RawProcessor
