# Roadmap

Future work for **RAWCAMPRO**, strictly within the declared scope: an Android
RAW camera app with in-app native + GPU processing. The first block finishes
the already-designed acceleration paths; the second adds CI; the third is
product hardening. All items stay inside the original vision — no new
domains (cloud, iOS, video productization).

Legend: 🔎 researched (see [research-log.md](research-log.md)) · 🧪 test strategy known · 📄 spec exists

## Next (v1.1.0) — finish the acceleration story

### 1. Real NEON SIMD demosaic 🧪
`simd_processing.cpp::bilinearDemosaicNEON` is an empty placeholder; the
scalar `DemosaicProcessor` (implemented, tested) is the reference. Implement
the NEON path with `arm_neon.h` intrinsics (16-bit loads, 8-pixel lanes),
keep the scalar fallback, and match the reference output pixel-by-pixel.
- Tests: golden-image compare vs. scalar; benchmark vs. scalar
  (`Phase3BenchmarkTest` already measures processing time — the harness is
  there).

### 2. Complete the GLSL demosaic compute shader 🧪
`demosaic.comp` currently outputs a gray fallback (compile-check stub).
Implement the neighbor-fetch bilinear (or [Malvar-He-Cutler](https://www.ipol.im/pub/art/2011/g_mhcd/) as a
follow-up — the researched filter gives ~5.5 dB better than plain bilinear on
edges). Tests: image-equivalence vs. CPU scalar on identical inputs, plus
the false-color/hot-pixel frag shaders already present.

### 3. Wire the SIMD/GPU path into the ISP pipeline 📄
`ISPPipeline`/`ThreadedISPPipeline` exist; the fast demosaic should be
selectable (CPU-scalar / CPU-NEON / GPU) with a config toggle, so the app
degrades gracefully on devices without compute-shader support.

## Then (v1.2.0) — CI & verification

### 4. CI pipeline 🧪
No `.github/workflows` exists; add a workflow: JDK 17 → SDK 35 (+ NDK, CMake)
→ `assembleDebug` → `test` → `assembleAndroidTest` + instrumented run if an
emulator is available. Include the benchmark test as a non-gating
informational step initially.
- This repo's "no CI" is the greatest trust gap; it also verifies the
  native build on a clean runner.

### 5. Instrumented capture tests 🧪
`CaptureIntegrationTest`, `Phase3IntegrationTest`, `Phase3BenchmarkTest` exist
but need a device/emulator; standardize the test matrix (API 30 emulator +
one device if available) and make them gating.

## Later (v1.3.0) — hardening

### 6. DNG export completeness 🧪
`DngExporter` + native writer work; complete EXIF/XMP metadata embedding
(timestamp sync, gyro, lens, WB), verify output opens in desktop raw
processors (Lightroom/Darktable).

### 7. Cleanup & hygiene 📄
- Remove committed debug artifacts: `build_log.txt`, `logcat_output.txt`,
  `startup_logs.txt`, `tap_test.txt`, `ui_dump.xml`, `screenshot_test.png`
  (2.5 MB), `current_ui.png`, `app_screenshot_test.png`, `.idea/`,
  `.vscode/` (gitignore them). This drops ~5 MB and stops secret/path
  leakage through logs.
- Add LICENSE (MIT matches the org pattern, owner to decide) — [commits.md](commits.md) §5.

### 8. Release readiness 📄
Sign a release keystore, `assembleRelease` (minify + shrink already
configured), attach APK to a GitHub release — [spec-delivery.md](spec-delivery.md) §5.

## Explicitly out of scope (do not add without a plan revision)

Cloud sync/upload · video productization (scaffolding exists, not a vision) ·
iOS/desktop · subscription/monetization.

## Release checklist (every version)

1. `./gradlew test` green locally; CI green once §4 lands — [spec-ci.md](spec-ci.md)
2. [changelog.md](changelog.md) updated (Keep a Changelog)
3. Version bumped in `app/build.gradle.kts`
4. [commits.md](commits.md) convention respected; docs cross-links intact