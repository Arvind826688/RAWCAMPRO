# Security (security.md)

Threat model for RAWCAMPRO — an Android camera app with CAMERA,
RECORD_AUDIO, storage, and Bluetooth permissions, processing RAW capture
data locally.

*(This restored file coexists with the pre-existing `SECURITY.md` policy,
which remains authoritative for the disclosure process.)*

## 1. Security stance (plain statement)

The app captures photos/audio on-device, processes them locally (native C++
+ GLSL), and writes DNG/JPEG files. No network code exists; nothing is
transmitted. The risks that matter: camera/mic misuse, storage access,
Bluetooth routing, and processing-buffer bugs in native code.

## 2. Permission threat model

| Permission | Legit use | Risk if abused | Posture |
|---|---|---|---|
| CAMERA | core capture | surreptitious capture | Runtime grant; capture only via UI-initiated session |
| RECORD_AUDIO | audio capture for video | surreptitious recording | Runtime grant; `@SuppressLint` documents caller-gated start |
| READ/WRITE_EXTERNAL_STORAGE | DNG/JPEG output | broad file access | `requestLegacyExternalStorage`; scoped-storage migration is roadmap §6 |
| BLUETOOTH_CONNECT | BT audio routing | audio redirection | BT manager only on user command |

## 3. Native-buffer security (the interesting surface)

| Risk | Bound |
|---|---|
| JNI null/direct-buffer misuse | `GetDirectBufferAddress` null-guards; non-direct buffers rejected |
| Native memory errors in demosaic/color | pure read→write transforms over caller-owned buffers; no allocation in the hot loops; scalar code is bounds-clamped (`getRaw`) |
| fd handling | ownership documented; `fsync` before close; detached vs Java-owned FDs distinguished |
| `-ffast-math` | FP rounding only — no security posture change |

## 4. Data & transmission posture

| Fact | Detail |
|---|---|
| Residency | all local (buffers, files, prefs) |
| Network | none (no HTTP/socket code) |
| EXIF/location | city-level metadata written by DngExporter as configured; no location permission declared |
| Debug artifacts | stray committed logs may contain device paths — removed in roadmap §4 |

## 5. Supply chain

Libraries: androidx (camera/lifecycle/datastore/media3/exif), kotlin,
coroutines, LeakCanary (debug), Material. No Dependabot manifest currently —
roadmap §4 adds it. No network-transitive concerns beyond standard Maven.

## 6. Reporting

Personal educational project — no bounty/SLA. Open an issue at
https://github.com/Arvind826688/RAWCAMPRO/issues. The pre-existing
SECURITY.md covers the disclosure-process posture.