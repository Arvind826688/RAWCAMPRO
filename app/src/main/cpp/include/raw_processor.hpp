#pragma once

#include <cstdint>

class RawProcessor {
public:
    void bilinearDemosaic(const uint16_t* input, uint8_t* output, int width, int height);
};
