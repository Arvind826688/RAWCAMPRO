# Terms of Service

**Effective date:** 2026-12-19 · **Project:** RAWCAMPRO · **Maintainer:**
Arvind826688 (UnnatSystems)

These terms govern use of the RAWCAMPRO **source code, APKs, documentation,
and repository services** (issues, PRs). By cloning, building, installing, or
contributing, you agree to them. **The repository has no LICENSE file** —
until one is added (roadmap §7), default copyright terms apply: all rights
reserved by the author, with implicit permission for personal/educational
use of the code as published.

## 1. What this software is (and is not)

A **local Android RAW camera**: manual camera controls, in-app RAW
processing (native C++ + shaders), DNG/JPEG export, and audio capture. It
is not: a networked service, a cloud-storage app, or a guaranteed-accurate
photometric instrument (processing is best-effort engineering).

## 2. Data responsibility

Captures stay on your device ([privacy-policy.md](privacy-policy.md) §3).
You are responsible for what you photograph/record and for the privacy of
the subjects.

## 3. Acceptable use (repository services)

- Be civil; no harassment, hate, or abuse ([GitHub Community Guidelines](https://docs.github.com/en/site-policy/github-terms/github-community-guidelines) as baseline).
- No spam, advertising, or malicious payloads; no CI abuse.
- Do not attach real personal photos/location-bearing captures to issues —
  synthetic test images only.

The maintainer may remove content or restrict repository features for
violations.

## 4. Contributions

- Welcome within the documented scope ([plan.md](plan.md) §2) — the
  SIMD/GPU completion items ([roadmap.md](roadmap.md) §1) are the priority.
- Contribution licensing awaits the LICENSE decision (§1) — by opening a PR
  you agree your contribution will be licensed under whatever license the
  maintainer selects.
- Conventions: [commits.md](commits.md); native changes need matching tests
  ([roadmap.md](roadmap.md) §1); camera-permission changes need a
  [security.md](security.md) review.

## 5. Warranty and liability

Provided **"AS IS", WITHOUT WARRANTY OF ANY KIND** (and without a license
grant beyond the implicit personal-use permission noted in §1 until the
LICENSE lands); the authors are **not liable** for any claim or damages —
including data loss from RAW processing, storage failures, or the accuracy
of photometric/color outputs.

## 6. Availability

Best-effort, zero-SLA personal project. The SIMD/shader stubs and missing CI
are documented limitations, not hidden ([plan.md](plan.md) §3,
[spec-ci.md](spec-ci.md) §1).

## 7. Third-party services

- **GitHub** hosts the project under [GitHub's Terms](https://docs.github.com/en/site-policy/github-terms/github-terms-of-service).
- The app contacts **no third-party services** ([privacy-policy.md](privacy-policy.md) §3).

## 8. Changes to these terms

Changes land as commits to this file with a new effective date and a
[changelog.md](changelog.md) note. Continued use of repository services
after a change constitutes acceptance.

## 9. Contact

Open an issue at https://github.com/Arvind826688/RAWCAMPRO/issues.