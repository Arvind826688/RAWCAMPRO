# Spec — i18n (spec-i18n)

Localization posture for the camera app.

## 1. Current state (and why)

- **UI language:** English only; strings inline in Kotlin/XML.
- **No resource extraction** beyond app_name/manifest basics — no locale
  catalog yet.

## 2. What is already locale-safe

| Aspect | State |
|---|---|
| Numeric/histogram | locale-independent pixel math |
| EXIF/DNG | binary metadata, no locale parsing |
| dBFS meter | unit-less |
| Currency/dates | none used |

## 3. Boundaries (documented, accepted)

- Inline strings must move to `res/values/strings.xml` before non-English
  support; roadmap polish item.
- Camera control naming (EV, WB, ISO) is inherently universal.

## 4. Rules for contributors

1. New user-visible strings into `values/strings.xml`, referenced from
   Kotlin (`getString`/`stringResource`) — never hardcode.
2. No locale-sensitive parsing of numeric inputs.
3. EXIF metadata fields written per spec (English values are fine for
   software-written EXIF).

## 5. Revisit triggers

Open an ADR before localizing if Play Store distribution or non-English
users are targeted. Estimated shape: string-resource extraction + `values-XX/`
— a MINOR release.