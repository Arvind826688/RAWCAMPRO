# Decisions (Architecture Decision Records)

Significant decisions with lasting consequences, newest last. Format:
context → decision → consequences → status. Verified against the code before
recording.

---

## ADR-RC-1: RAW-first capture with native processing

- **Status:** Accepted (initial design; reaffirmed)
- **Context:** Pro-capture apps either save RAW untouched (Lightroom-style)
  or process inline (GCam-style). This app chose inline native processing.
- **Decision:** Camera2 RAW_SENSOR → direct buffers → C++17 demosaic/
  color-correct → DNG export; JPEG as companion output.
- **Consequences:** (+) True in-app RAW pipeline; no external RAW
  dependency. (−) Native correctness burden; the untested-performance
  question is why CI is the roadmap's first gap.

## ADR-RC-2: Scalar-first, SIMD-later processing implementation

- **Status:** Accepted (initial); **partial** — NEON not implemented
- **Context:** A NEON path was scaffolded (`simd_processing.cpp`) before the
  scalar reference existed.
- **Decision:** Implement scalar first (done: demosaic + color correction +
  RGB→YUV), then port to NEON with golden-equivalence tests
  ([roadmap.md](roadmap.md) §1).
- **Consequences:** (+) Correct baseline exists; bottlenecks measured by
  `DemosaicProcessor::lastStats`. (−) Original README claimed SIMD as
  complete — corrected in this docs pass ([spec-engine.md](spec-engine.md) §4).

## ADR-RC-3: CPU pipeline as the default; GPU as an option (design intent)

- **Status:** Accepted (design), partially implemented
- **Context:** GLSL compute demosaic exists as a stub; GpuIspProcessor exists.
- **Decision:** Keep CPU-native as the correctness/normal path; GPU compute
  is an optional acceleration once the shader is complete and
  equivalence-tested.
- **Consequences:** (+) Robust default. (−) Duplicated implementations
  (CPU/GPU) need a shared golden-image suite — planned in roadmap §2.

## ADR-RC-4: fd-ownership clarity in NativeWriter

- **Status:** Accepted (initial; trace-confirmed)
- **Context:** ParcelFileDescriptor can be Java-owned or detached.
- **Decision:** Detached FDs are closed in C++ (`close()` after `fsync`);
  Java-owned FDs are closed by their owner. Documented in
  `native_writer.cpp` comments.
- **Consequences:** (+) No double-close/leak errors; (−) callers must
  respect the contract — a documented requirement, not enforcement.

## ADR-RC-5: No CI until the pipeline is wired (PROPOSED)

- **Status:** Proposed (2026-12-19, documentation pass)
- **Context:** No workflow exists; tests run locally; native+emulator CI
  needs NDK/CMake/emulator setup.
- **Proposal:** Add the [spec-ci.md](spec-ci.md) §2 pipeline (build → unit →
  instrumented, emulator-based) as the first engineering task of v1.2.0;
  before then, keep "no CI" explicit rather than simulating it.
- **Consequences:** (+) One honest gap at a time; (−) no automated
  verification until it lands.
- **Decision needed from:** repo owner (schedule/priority). No action in
  this docs pass.

## ADR-RC-6: English-only, no i18n infrastructure

- **Status:** Accepted (2026-12-19, documentation pass)
- **Context:** Camera UI strings are inline; the app targets a technical
  audience.
- **Decision:** English-only; contributors move new strings to resources
  first ([spec-i18n.md](spec-i18n.md) §4).
- **Consequences:** (+) No resource plumbing today; (−) localization later
  is a MINOR.