# Research Log

Sources consulted and findings applied during the documentation restoration
(2026-12-19). Format: what was researched → what was learned → where it
landed.

## R1 — Repo-state facts (verified, not assumed)

**Sources:**
- The repository API: tree (~120 files), metadata (`license: null`, default
  branch `master`), run history (**empty** — no workflow file exists).

**Findings applied:**
- **Two README overclaims corrected:** "SIMD processing" (NEON functions are
  empty placeholders) and the GLSL compute demosaic (gray-fallback stub).
  Both are now honestly marked Planned ([plan.md](plan.md) §3,
  [spec-engine.md](spec-engine.md) §4–5).
- No CI (no `.github/workflows`; empty run list) — the largest trust gap;
  planned in [spec-ci.md](spec-ci.md), [roadmap.md](roadmap.md) §4.
- Committed debug artifacts (logs, 4+ MB screenshots, `.idea/`, `.vscode/`)
  — cleanup planned in roadmap §7.

## R2 — Camera2 RAW capture & DNG export (authoritative)

**Sources:**
- [android/camera-samples – Camera2Basic](https://github.com/android/camera-samples) — `DngCreator` is the Camera2-API utility for saving RAW as DNG.
- [Android NDK camera group reference](https://developer.android.com/ndk/reference/group/camera) — native camera session APIs this app links (camera2ndk/mediandk).

**Findings applied:**
- The app's RAW_SENSOR + Kotlin `DngExporter` + native fd writer stacks
  correctly on the platform contract; DNG completeness (EXIF/XMP metadata)
  is a roadmap item (§6) grounded in the DngCreator reference.
- Native camera group linkage (`camera2ndk`, `mediandk`) documented in
  [spec-backend.md](spec-backend.md) §2.

## R3 — Demosaic algorithm standards

**Sources:**
- [Malvar–He–Cutler linear demosaicking (IPOL)](https://www.ipol.im/pub/art/2011/g_mhcd/) — 5×5 linear filters, ~5.5 dB PSNR improvement over bilinear (Stanford paper corroborates).
- [OpenImageIO ImageBufAlgo](https://openimageio.readthedocs.io/en/stable/imagebufalgo.html) — bilinear vs. MHC trade-off in practice.

**Findings applied:**
- The implemented scalar demosaic is bilinear (correct baseline); the
  roadmap (§2) proposes MHC as the quality upgrade for the GPU path —
  consistent with the standards (planned, not claimed).
- The NEON implementation plan (intrinsics, 8-pixel lanes, golden-vs-scalar
  equivalence) is grounded in the existing `arm_neon.h` scaffold
  ([roadmap.md](roadmap.md) §1).

## R4 — OSS/GDPR framing for a camera app

**Sources:**
- [TermsFeed – Will GDPR affect open-source projects?](https://www.termsfeed.com/blog/gdpr-open-source/)
- [GDPR.eu – privacy notice guidelines](https://gdpr.eu/privacy-notice/)

**Findings applied:**
- Local-only processing → user is controller/processor; privacy policy
  leads with "no transmission" and the permission disclosure
  ([privacy-policy.md](privacy-policy.md) §2–4).

## Accuracy checks performed during restoration

- Read `simd_processing.cpp` line-by-line — confirmed both NEON functions
  are placeholders/scalar before marking them Planned.
- Read `demosaic.comp` — confirmed the gray-fallback compile-check body
  before marking it a stub.
- Read `demosaic.cpp` — confirmed the scalar bilinear demosaic is real
  (black/white level, 4 Bayer patterns, stats).
- Read `native_writer.cpp` — confirmed fd ownership + fsync contract.
- Read the manifest + CMakeLists + version catalog before documenting the
  build/permission surface.
- Handled the `SECURITY.md`/`security.md` case-collision the same way as
  prior repos (upstream kept aside, cross-referenced).

## Open questions raised (tracked, not decided)

1. LICENSE selection (MIT suggested to match the org) — roadmap §7.
2. CI scope (emulator matrix depth) — roadmap §4.
3. DNG metadata completeness target (Lightroom/Darktable round-trip) —
   roadmap §6.