# Spec — Visual (spec-visual)

Presentation standards: camera UI, shaders, docs voice.

## 1. UI visual contract

| Element | Spec |
|---|---|
| Layout | views + Material (appcompat/constraintlayout) |
| Screens | MainActivity (launcher), CameraPreviewActivity (portrait preview) |
| Dialogs/panels | exposure/WB/focus control surfaces |
| Theme | `Theme.RawCameraApp`, values/values-night palettes exist |

## 2. Shader output contract

| Shader | Role |
|---|---|
| `false_color.frag` | inspection: false-color rendering |
| `hot_pixel_shader.frag` | hot-pixel visualization |
| `demosaic.comp` | GPU demosaic (stub: gray fallback — marked in-engine) |

Shader outputs feed preview/debug views, not the exported DNG (export uses
the CPU/native path).

## 3. Documentation diagrams & voice

- `flowchart TD` for architecture, kept accurate to the module map.
- Statuses exactly: **Implemented (traced)**, **Implemented (CI-verified)**,
  **Planned**, **Proposed**, **Out of scope** — the SIMD/GPU stubs are
  marked Planned everywhere ([plan.md](plan.md) §3).
- Naming: Kotlin camelCase; C++ snake_case; shader files lowercase with
  `.comp`/`.frag` ext; docs kebab-case.

## 4. Badges (README header)

| Badge | Source |
|---|---|
| CI | none exists — do not add until a workflow passes (roadmap §4) |
| License | none until LICENSE lands |
| Android/Kotlin | static shields only (no fake metrics) |

## 5. Numbers & presentation

- Raw pixel values: uint16; processed RGB: uint8; progress: floats 0–1.
- Timing stats: ms + pixels (from `DemosaicProcessor::lastStats`).