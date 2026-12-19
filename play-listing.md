# Play Listing — Hands-on Scenarios

Guided, self-verifying scenarios for RAWCAMPRO. Each play: goal, steps,
expected outcome. **No CI exists yet** — Play 1 is the verification gap;
Plays 2–5 map to committed tests.

## Play 1 — Build and unit-test locally (the only gate today)

- **Goal:** prove the stack compiles and tests pass.
- **Steps:** `./gradlew assembleDebug` then `./gradlew test`.
- **Expected:** APK + native lib build; unit suite (CameraAppTest,
  RawCameraTest, EncodingTest, AudioConfigTest, ImageReaderTest,
  PermissionTest, UiComponentTest) passes headless.
- **Why Play 1:** it's the entire current verification story
  ([spec-ci.md](spec-ci.md) §1).

## Play 2 — RAW capture on hardware

- **Goal:** the core loop end-to-end.
- **Steps:** install on a RAW-capable device → grant CAMERA → open
  viewfinder → adjust exposure/ISO/WB → shutter.
- **Expected:** RAW+JPEG session fires; thumbnail appears; `CaptureSessionManager`
  state machine holds.
- **Covers:** FR-1…FR-5 ([plan.md](plan.md) §4).

## Play 3 — DNG export + native writer

- **Goal:** file output correctness.
- **Steps:** capture RAW → export DNG → open the `.dng` in a desktop RAW
  processor or `identify` (ImageMagick).
- **Expected:** valid DNG; the fd-based `NativeWriter` completes with
  `fsync`; no torn files on kill (fd ownership contract —
  [spec-errors.md](spec-errors.md) §3).

## Play 4 — Audio capture + Bluetooth

- **Goal:** audio alongside capture.
- **Steps:** enable audio → record a few seconds → observe the dBFS meter;
  route to a BT device.
- **Expected:** `AudioEngine.amplitudeDb` tracks loudness (StateFlow);
  BT routing switches output.

## Play 5 — Benchmark instrumentation

- **Goal:** measure the scalar demosaic.
- **Steps:** run `Phase3BenchmarkTest` on device or exercise the native
  path; observe `DemosaicProcessor::lastStats`.
- **Expected:** ms + pixels recorded; the numbers are the baseline the
  roadmap's NEON work will beat ([roadmap.md](roadmap.md) §1).

## Play 6 — LUT grading round-trip

- **Goal:** the color path.
- **Steps:** load a CUBE LUT via `LUTLibraryManager` → apply to a captures
  → compare.
- **Expected:** the grade applies; parser handles the CUBE file.

## Play 7 — Manual control audit

- **Goal:** exposure/WB/focus semantics.
- **Steps:** EV slider, WB temp, AF mode, metering area changes → observe
  capture metadata.
- **Expected:** controls map to `CaptureConfig` fields and the session
  honors them (contract per `docs/CAMERA_CONTROL_GUIDE.md`).

## Play 8 — False-color / hot-pixel inspection

- **Goal:** the implemented fragment shaders.
- **Steps:** open the inspection overlay on a flat patch.
- **Expected:** false-color shows exposure zoning; hot pixels are
  highlighted.

## Play 9 — Contributor onboarding path

- **Goal:** clone → green → first change.
- **Steps:**
  1. Plays 1–2. 2. Read [plan.md](plan.md) §3 (honest status table) +
     [spec-engine.md](spec-engine.md) §4 (SIMD placeholders).
  3. Take a [roadmap.md](roadmap.md) §1 item (NEON demosaic or shader
     completion) — golden-equivalence tests required.
  4. Follow [commits.md](commits.md); native changes need JNI-facade tests.
- **Exit:** `./gradlew test` + `assembleDebug` green locally
  ([spec-ci.md](spec-ci.md)).