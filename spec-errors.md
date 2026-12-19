# Spec — Errors (spec-errors)

Error handling model for the capture/processing pipeline.

## 1. Error taxonomy

| Layer | Kind | Mechanism |
|---|---|---|
| Camera | session creation failure | `createCaptureSession` suspends with exception (`resumeWithException`) — callers handle |
| Camera | no RAW support | characteristics check in `RawCameraManager`; feature-gated UI |
| Native | null direct buffer | JNI null-guards return early (logged) |
| Native | write failure | `NativeWriter` returns −1 + `LOGE(errno)`; closed fd tracked |
| Processing | out-of-bounds pixel access | `getRaw` boundary clamping in demosaic |
| Audio | permission missing | `@SuppressLint("MissingPermission")` — caller must gate (documented contract) |
| Storage | EXIF/DNG metadata errors | DngExporter try/catch (traced) |

## 2. Failure-degradation ladder

| Failure | Degradation |
|---|---|
| RAW session fails | JPEG-only fallback; UI shows session error |
| SIMD/demosaic native error | scalar path remains (default) — robustness by design |
| DNG write fails | JPEG output still valid |
| Audio init fails | capture continues without audio |
| No RAW camera | app infos the user (characteristics gate) |

## 3. Native buffer discipline

- Direct ByteBuffers only (GetDirectBufferAddress contract — advertised in
  JavaDoc); non-direct/null buffers logged and skipped, never crashed.
- fd ownership (detached FDs closed in C++; Java-owned FDs closed by
  ParcelFileDescriptor) — documented in `native_writer.cpp` comments.

## 4. Silence vs. surfacing (documented)

Native failures log at `LOGE` and degrade; Kotlin capture errors surface via
suspendable exception to the UI. The asymmetric contract is deliberate
(native is best-effort; session validity is UI-critical).

## 5. Timeout/backpressure

No explicit capture timeouts (Camera2 callbacks govern); backpressure comes
from `RawFrameBufferPool` reuse limits; `FrameTimestampSynchronizer` drops
out-of-order frames (traced).

## 6. Known gaps (documented, roadmap)

| Gap | Path |
|---|---|
| No instrumented error-path tests on device | roadmap §5 |
| No global crash reporter | LeakCanary only (debug) |
| Golden-pixel error budget for native paths | roadmap §1 (§2 shaders) |

## 7. Message change policy

User-visible strings live in Compose/resources (extraction with i18n —
[spec-i18n.md](spec-i18n.md) §4); error-handling behavior — not strings —
is the tested contract.