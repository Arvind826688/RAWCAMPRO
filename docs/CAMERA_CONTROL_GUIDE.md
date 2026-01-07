# Camera Control Guide

## Manual Controls
RAWCAMPRO operates in full manual mode (`CONTROL_AE_MODE_OFF`).

### ISO (Sensitivity)
- **Range**: Device specific (typically 50 - 12800).
- **Usage**: Higher ISO = brighter image but more noise.
- **Code**: `builder.set(CaptureRequest.SENSOR_SENSITIVITY, isoValue)`

### Shutter Speed (Exposure Time)
- **Unit**: Nanoseconds (1s = 1,000,000,000ns).
- **Common Values**:
  - 1/24s = 41,666,666ns
  - 1/50s = 20,000,000ns
- **Code**: `builder.set(CaptureRequest.SENSOR_EXPOSURE_TIME, timeNs)`

### Focus
- **Mode**: Fixed / Manual (`CONTROL_AF_MODE_OFF`) or Continuous Video.
- **Focus Distance**: Diopters (0.0 = Infinity).
- **Code**: `builder.set(CaptureRequest.LENS_FOCUS_DISTANCE, diopters)`

## White Balance
- **Mode**: Manual (`CONTROL_AWB_MODE_OFF`).
- **Control**: Uses Color Correction Gains (R, G_even, G_odd, B).
- **Future**: Phase 3 will enable manual temperature (Kelvin) control interactions.
