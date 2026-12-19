# Spec — UX (spec-ux)

The camera-app experience.

## 1. Product shape

A viewfinder-first pro-capture app: preview with manual controls
(exposure/ISO, WB, focus, lens), RAW capture on shutter with burst/
bracketing/HDR options, then processing (demosaic, color, LUT) and export
(DNG/JPEG). Audio can accompany capture.

## 2. Core flows

| Flow | Elements |
|---|---|
| Viewfinder | preview surface, mode switcher (photo/burst/HDR/bracketing), manual controls |
| Capture | shutter → RAW+JPEG session, thumbnail |
| Manual control | EV/ISO slider, WB temp + tint, AF mode/area, exposure metering |
| Burst/HDR | burst engine, HDR capture + metadata |
| Bracketing | exposure steps, focus steps (focus stacking) |
| Post | ISP pipeline, LUT grade (CUBE library), DNG export |
| Audio | record toggle, Bluetooth routing, level meter (dBFS) |

## 3. Interaction principles

1. **Pro capture first** — manual controls are front-and-center; the
   `docs/CAMERA_CONTROL_GUIDE.md` documents them.
2. **RAW is first-class** — the pipeline is RAW-centric (RAW_SENSOR +
   native processing), JPEG is a companion output.
3. **Feedback is visible** — histogram, exposure indicators, dBFS meter;
   false-color and hot-pixel shaders as inspection tools.

## 4. UX anti-goals (scope)

No cloud/import framing, no social sharing, no video-product surface
(scaffolding only), no latency-pride claims until the SIMD/GPU paths are
real ([spec-engine.md](spec-engine.md) §4).