# Commits — Convention & History

Commit conventions plus the verified development history grounding
[changelog.md](changelog.md).

## 1. Convention

Conventional Commits style: `type: imperative summary` (lowercase, no
trailing period, ≤72 chars). Types: `feat`, `fix`, `test`, `ci`, `docs`,
`chore`, `build`, `perf`. Dependabot-style bumps use the ecosystem's own
wording where they appear.

## 2. Remote-first workflow note

Changes land via the GitHub Contents API (file-by-file commits). **Default
branch: `master`** — pushes and any future CI must target `master`.

## 3. Verified history

### v1.0.0 — initial implementation (as committed, 2026-12-18)
- Capture layer (CaptureSessionManager, BurstCaptureEngine, Bracketing,
  FocusBracketing, HDR+metadata, Exposure/WB controllers, ImageReader,
  buffer pool, dual pipeline, timestamp sync, gyro, lens, capture state).
- Native C++17: scalar demosaic + color correction + RGB→YUV + fd writer +
  JNI (`native-lib`, `native_camera`); CMake with per-ABI NEON flags.
- Shaders: `demosaic.comp` (stub), `false_color.frag`, `hot_pixel_shader.frag`.
- Kotlin processing: ISP pipelines, GpuIspProcessor, ProxyEncoder,
  Panorama, fusion, histogram, log profile.
- LUT (CUBE parser + library), DngExporter, AudioEngine + Bluetooth.
- Tests: 6 unit files + 4 instrumented files (incl. Phase3 benchmarks).
- Docs: `docs/` ARCHITECTURE/CAMERA_CONTROL/SETUP/TROUBLESHOOTING/PHASE_*.
- Community files: CONTRIBUTING, SECURITY, bug-report template, PR template.
- Debug artifacts committed (logs, screenshots, `.idea/`, `.vscode/`).

### Documentation restoration (2026-12-19)
`docs:` batch adding the 22-file documentation system with README
cross-links. No CI gate exists to verify it; validated by the restoration's
own file-count and trace checks.

## 4. Lessons encoded

1. **"SIMD" in a README is a claim, not a capability** — both NEON
   functions are placeholders; this restoration corrected the record and
   turned the claim into an explicit roadmap item ([roadmap.md](roadmap.md) §1).
2. **Stubs should be labelled stubs** — `demosaic.comp`'s gray fallback is
   honest code; the docs now say so ([spec-engine.md](spec-engine.md) §5).
3. **No CI ⇒ no verified build** — until a workflow exists, "green" means
   nothing; the docs keep that front-and-center ([spec-ci.md](spec-ci.md)).
4. **Debug artifacts leak** — committed logs/screenshots can contain device
   paths; cleanup is roadmap §7.

## 5. Pending maintainer decisions (recorded, not acted on)

- LICENSE selection — roadmap §7.
- CI scheduling/priority — ADR-RC-5.
- DNG metadata completeness target — roadmap §6.

## 6. Documentation commits

Docs land as `docs:` commits. Docs-only batches must not touch `app/src`,
`cpp/`, or Gradle/CMake files; the (future) CI suite is the no-regression
guard once it lands ([spec-ci.md](spec-ci.md) §2).