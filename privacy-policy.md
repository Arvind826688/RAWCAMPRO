# Privacy Policy

**Effective date:** 2026-12-19 · **Project:** RAWCAMPRO · **Maintainer:**
Arvind826688 (UnnatSystems)

## 1. Scope

This policy covers the RAWCAMPRO **software** (Android app, native libs,
docs) and its **repository** on GitHub.

## 2. The short version

RAWCAMPRO is a **local RAW camera**. Photos and audio you capture are
processed **on your device** and written as DNG/JPEG files or audio
buffers. **Nothing is transmitted anywhere** — the app has no networking
code and no accounts. The permissions it asks for (camera, microphone,
storage, Bluetooth) are exactly what a camera needs and nothing more.

## 3. Data the software processes

| Data | Where | Purpose |
|---|---|---|
| RAW sensor frames | in-memory buffers → DNG/JPEG on device | capture/processing |
| Audio (when recording) | in-memory buffers | capture |
| Gyro samples | in-memory, frame-correlated | stabilization metadata |
| App preferences | DataStore (on-device) | settings |
| Stray debug artifacts | committed logs/screenshots in the repo | removed per roadmap §4 |

**None of the above is transmitted.** No network code exists
([security.md](security.md) §4).

## 4. Permission disclosure (please read)

- **Camera**: required; capture only starts from explicit UI action.
- **Microphone**: audio capture only while recording is active.
- **Storage**: files are written under your chosen/app media locations;
  legacy external-storage request is being migrated to scoped storage
  (roadmap §6).
- **Bluetooth**: only for routing audio output to BT devices on your
  command.

## 5. Data the project's infrastructure processes (GitHub)

Repository interactions are governed by [GitHub's Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement).
The planned CI builds public source on runners; no user data exists in the
repo; no secrets are used. **Please don't attach real photos with personal
or location content to issues** — synthetic test images only.

## 6. Your rights

- **App data:** you are the controller and processor — images/audio remain
  yours on your device; erase by deleting the files.
- **Repository data:** for personal data in commits/issues you authored,
  open an issue and the maintainer will assist via GitHub's processes.
- The project performs no processing of personal data on behalf of its
  users ([research-log.md](research-log.md) R4).

## 7. Children

General-audience camera tool; no personal data is collected from anyone by
the project itself.

## 8. Changes

Material changes land as commits to this file with a new effective date and
a [changelog.md](changelog.md) note. Any feature adding network, sync,
accounts, or cloud processing (all out of scope — [plan.md](plan.md) §2)
requires a plan revision, an ADR, and a fresh review of this policy first.

## 9. Contact

Open an issue at https://github.com/Arvind826688/RAWCAMPRO/issues.