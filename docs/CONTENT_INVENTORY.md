# GIYO Content Inventory and Provenance Triage

Status: **Initial static inventory — not a complete legal or pedagogical review**  
Repository ref inspected: `main` at the time of inventory  
Inspection date: 2026-12-25

## Why this inventory exists

GIYO is an MIT-licensed application repository, but individual learning datasets and textbook-aligned material may have separate copyright and redistribution terms. A file being present in the repository, or compiled into Kotlin source, is not evidence that GIYO owns it or may redistribute it.

## Confirmed Android asset files

The following files were present under `app/src/main/assets/` during inspection:

| File | Approx. size | Current disposition |
|---|---:|---|
| `ja_en.tsv` | 15.83 MB | Hold; upstream origin/version/license unresolved |
| `en_hi.tsv` | 1.31 MB | Hold; upstream origin/version/license unresolved |
| `gloss_ar.tsv` | 1.26 MB | Hold; upstream origin/version/license unresolved |
| `gloss_bn.tsv` | 1.69 MB | Hold; upstream origin/version/license unresolved |
| `gloss_de.tsv` | 1.07 MB | Hold; upstream origin/version/license unresolved |
| `gloss_es.tsv` | 1.04 MB | Hold; upstream origin/version/license unresolved |
| `gloss_fr.tsv` | 1.08 MB | Hold; upstream origin/version/license unresolved |
| `gloss_hi.tsv` | 1.68 MB | Hold; upstream origin/version/license unresolved |
| `gloss_ja.tsv` | 1.13 MB | Hold; upstream origin/version/license unresolved |
| `gloss_kn.tsv` | 1.85 MB | Hold; upstream origin/version/license unresolved |
| `gloss_ta.tsv` | 1.98 MB | Hold; upstream origin/version/license unresolved |
| `gloss_te.tsv` | 1.86 MB | Hold; upstream origin/version/license unresolved |
| `gloss_ur.tsv` | 1.31 MB | Hold; upstream origin/version/license unresolved |
| `kanji.tsv` | 148 KB | Hold; upstream origin/version/license unresolved |
| `verbs.tsv` | 380 KB | Hold; upstream origin/version/license unresolved |

The app currently opens several of these files directly from Android assets:
- `Gloss.kt` reads `gloss_<lang>.tsv`.
- `DictionaryData.kt` reads `en_hi.tsv` and `ja_en.tsv`.
- `Verbs.kt` reads `verbs.tsv`.
- `Data.kt` reads `kanji.tsv`.

These are direct runtime dependencies today. Do not move or rename them until a compatible migration and regression test exists.

## Confirmed embedded Kotlin content

Static inspection found substantial learning content embedded in source files:

| File | Observed content | Risk / required action |
|---|---|---|
| `Oxford.kt` | Lessons explicitly labelled Oxford 5000 and official Oxford word counts | Block redistribution pending source and permission verification; prepare original replacement content if rights cannot be established |
| `Genki.kt` | Lessons and vocabulary explicitly labelled Genki textbook chapters | Review every record for textbook-derived expression; do not assume isolated vocabulary is automatically free to republish |
| `Jfz.kt` | Lessons labelled Japanese From Zero book lessons | Verify source and permissions; replace with independently authored syllabus/content if unclear |
| `Data.kt` | Large embedded course, phrase, and example collections; includes Genki references | Trace each collection to author/source and separate original from derived material |
| `Examples.kt`, `TargetExamples.kt`, `KanjiWords.kt`, `Oxford.kt` | Large embedded example/word collections | Provenance and originality review required before production redistribution |

The inventory is based on file names, code references, and visible labels/content. It does not establish that every entry is infringing or unlicensed. It identifies material requiring source-level review.

## Current loading architecture

The TSV files are read directly from the APK's `assets` directory. There is no verified content-pack downloader or manifest enforcement in the inspected paths. The first implementation step should therefore be governance and validation, not a blind file relocation.

## Required migration policy

1. Preserve the current app behaviour while content provenance is investigated.
2. Assign every independently distributable pack a stable ID and semantic version.
3. Require source URL, exact release/commit, retrieval date, SPDX identifier or explicit license label, attribution, redistribution status, and SHA-256.
4. Block pack installation and release when `redistributionStatus` is `blocked` or `review-required`.
5. Treat CC BY-SA obligations as pack-level obligations; do not merge ShareAlike material into the MIT application source as if it became MIT.
6. Separate app code, original GIYO-authored lessons, and third-party content packs.
7. Keep large optional datasets out of the base APK when their license permits optional distribution and offline use remains supported after download.
8. Keep source notices and modification records with each pack. Provide an in-app Sources & Licenses screen before public distribution.
9. Validate schema, checksums, record shape, duplicate rate, encoding, and language coverage before a pack is approved.
10. Preserve rollback to the previous known-good pack version.

## Next implementation gate

Before changing runtime loaders:
- map every content collection to the screen/repository that consumes it;
- obtain upstream source evidence for each TSV and embedded dataset;
- choose the canonical internal record model for vocabulary, grammar, examples, kanji, and dictionary entries;
- implement a loader that supports both existing bundled assets and versioned packs;
- add tests for missing files, malformed rows, duplicate IDs, unsupported schema versions, blocked licenses, and checksum mismatch.

## Build pipeline

The repository contains a GitHub Actions workflow at `.github/workflows/build.yml` that runs `./gradlew --no-daemon assembleDebug` on pushes to `main` and manual dispatch, then uploads the debug APK as an artifact. This inventory did not run that workflow or verify a build result.
