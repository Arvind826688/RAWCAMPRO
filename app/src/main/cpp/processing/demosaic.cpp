#include "demosaic.hpp"
#include <algorithm>
#include <chrono>

namespace RawProcessor {

    DemosaicProcessor::DemosaicProcessor(int width, int height, BayerPattern pattern)
        : width_(width), height_(height), pattern_(pattern), lastStats_{0, 0} {
    }

    DemosaicProcessor::~DemosaicProcessor() {
    }

    void DemosaicProcessor::process(const uint16_t* rawInput, uint8_t* rgbOutput, int blackLevel, int whiteLevel) {
        auto startTime = std::chrono::high_resolution_clock::now();

        // Helper to normalize pixel value
        // Note: We clamp to [0, 255] and handle black level subtraction
        auto normalize = [&](int val) -> uint8_t {
            int adjusted = val - blackLevel;
            if (adjusted < 0) adjusted = 0;
            // Use floating point ops or integer math for scaling?
            // Integer math: (val * 255) / (white - black) -> potentially slow divide?
            // Optimization: Precompute scale factor
            float scale = 255.0f / (float)(whiteLevel - blackLevel);
            int res = (int)(adjusted * scale);
            if (res > 255) res = 255;
            return (uint8_t)res;
        };

        // Get pixel helpers for boundary 
        auto getRaw = [&](int x, int y) -> uint16_t {
            if (x < 0) x = 0; else if (x >= width_) x = width_ - 1;
            if (y < 0) y = 0; else if (y >= height_) y = height_ - 1;
            return rawInput[y * width_ + x];
        };

        // Iterate through all pixels
        // TODO: Optimize boundary checks (handle center block separately)
        for (int y = 0; y < height_; ++y) {
            for (int x = 0; x < width_; ++x) {
                int outIdx = (y * width_ + x) * 3;
                
                // Determine the CFA color at this position
                // RGGB Pattern:
                // R G R G
                // G B G B
                
                // 0: R, 1: G_r, 2: G_b, 3: B (conceptually)
                
                // Effective logic based on coordinates and pattern code
                // pattern 0 (RGGB): (0,0) is R. 
                // x%2, y%2 -> 0,0=R, 1,0=G, 0,1=G, 1,1=B
                
                bool isRedRow = ((y & 1) == 0);
                if (pattern_ == BayerPattern::GBRG || pattern_ == BayerPattern::BGGR) isRedRow = !isRedRow;
                
                bool isRedX = ((x & 1) == 0);
                if (pattern_ == BayerPattern::GRBG || pattern_ == BayerPattern::BGGR) isRedX = !isRedX;

                // For RGGB (0):
                // (0,0) -> y even, x even -> Red
                
                // Map based on std Bayer definitions:
                // RGGB: R at (0,0), G at (1,0), G at (0,1), B at (1,1)
                
                int colorCase = -1; // 0=Red, 1=Green(RedRow), 2=Green(BlueRow), 3=Blue
                
                // Simplify to just Red, Green, Blue pixel types
                // Standard logic:
                // If it's a Red pixel: R=raw, G=avg(neighbors), B=avg(diagonals)
                // If it's a Green pixel (Red row): R=avg(horizontal), G=raw, B=avg(vertical)
                // etc.
                
                // Let's deduce what the CURRENT pixel is
                // Pattern offsets
                int xOff = 0;
                int yOff = 0;
                if (pattern_ == BayerPattern::GRBG) xOff = 1;
                if (pattern_ == BayerPattern::GBRG) yOff = 1;
                if (pattern_ == BayerPattern::BGGR) { xOff = 1; yOff = 1; }
                
                int pxType = ((y + yOff) & 1) * 2 + ((x + xOff) & 1);
                // 0 = Red
                // 1 = Green (on Red row) -> actually Green (since row is even+yoff)
                // Wait, standard RGGB:
                // (0,0) -> 0 -> R
                // (1,0) -> 1 -> G
                // (0,1) -> 2 -> G
                // (1,1) -> 3 -> B
                
                int r = 0, g = 0, b = 0;

                if (pxType == 0) { // Red Pixel center
                    r = getRaw(x, y);
                    g = (getRaw(x-1, y) + getRaw(x+1, y) + getRaw(x, y-1) + getRaw(x, y+1)) / 4;
                    b = (getRaw(x-1, y-1) + getRaw(x+1, y-1) + getRaw(x-1, y+1) + getRaw(x+1, y+1)) / 4;
                } else if (pxType == 1) { // Green Pixel (Red row/horizontal)
                    r = (getRaw(x-1, y) + getRaw(x+1, y)) / 2;
                    g = getRaw(x, y);
                    b = (getRaw(x, y-1) + getRaw(x, y+1)) / 2;
                } else if (pxType == 2) { // Green Pixel (Blue row/vertical)
                    // In RGGB, this is row 1, col 0. G. Neighbors are B (x+1), R (y-1)
                    // Wait, row 1 (odd). (0,1) is G.
                    // Top: (0,0) R. Bottom: (0,2) R. Left: (-1,1). Right: (1,1) B.
                    // So vertical neighbors are R, horizontal are B.
                    r = (getRaw(x, y-1) + getRaw(x, y+1)) / 2;
                    g = getRaw(x, y);
                    b = (getRaw(x-1, y) + getRaw(x+1, y)) / 2;
                } else { // Blue Pixel center
                    r = (getRaw(x-1, y-1) + getRaw(x+1, y-1) + getRaw(x-1, y+1) + getRaw(x+1, y+1)) / 4;
                    g = (getRaw(x-1, y) + getRaw(x+1, y) + getRaw(x, y-1) + getRaw(x, y+1)) / 4;
                    b = getRaw(x, y);
                }
                
                rgbOutput[outIdx + 0] = normalize(r);
                rgbOutput[outIdx + 1] = normalize(g);
                rgbOutput[outIdx + 2] = normalize(b);
            }
        }

        auto endTime = std::chrono::high_resolution_clock::now();
        std::chrono::duration<float, std::milli> duration = endTime - startTime;
        
        lastStats_.processingTimeMs = duration.count();
        lastStats_.pixelsProcessed = width_ * height_;
    }

    DemosaicProcessor::Stats DemosaicProcessor::getLastStats() const {
        return lastStats_;
    }

} // namespace RawProcessor