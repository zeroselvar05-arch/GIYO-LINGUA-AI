# Upstream Provenance Investigation

Investigation date: 2026-12-25  
GIYO repository: https://github.com/zeroselvar05-arch/GIYO-LINGUA-AI  
Upstream repository: https://github.com/codegeasse1/kotoba-learn

## Confirmed repository lineage

GitHub repository metadata identifies GIYO-LINGUA-AI as a fork of `codegeasse1/kotoba-learn`. The upstream repository metadata reports an MIT repository license. This establishes the code lineage and repository-level license metadata; it does **not** prove that every dataset or textbook-derived item in the repository is licensed under MIT.

Upstream README explicitly describes the project as including:
- the official Oxford 5000 word list;
- Genki 1 textbook vocabulary and grammar;
- Japanese From Zero Book 1 vocabulary and grammar;
- a Japanese-English dictionary with approximately 217,686 entries;
- an English-Hindi dictionary with approximately 25,656 entries;
- a 2,136-entry Jōyō kanji table;
- 12 language gloss tables, including Arabic.

These are upstream project claims, not independent confirmation of ownership or redistribution permission.

## Source-history evidence

The following Git history was retrieved from the upstream repository's GitHub API:

| Content | First relevant upstream commit found | Commit message / evidence | What remains unknown |
|---|---|---|---|
| `ja_en.tsv` | `3f4a7a2267525ee5ea4936cf27c0053d6950def7` (2026-08-28) | “Add offline dictionary: 217k JA→EN + 25.6k EN→Hindi” | Original dictionary source, release/version, data license, attribution |
| `en_hi.tsv` | `3f4a7a2267525ee5ea4936cf27c0053d6950def7` (2026-08-28) | Same dictionary commit | Original wordlist/translation source and license |
| `kanji.tsv` | `59a99ed5650d27f23098de43ee606902466d86e5` (2026-08-28) | “full, 2,136 Jōyō kanji” | Exact upstream data source/version/license and attribution |
| `gloss_*.tsv` | `ebabc6c0e9f185e7dd123264bf88d6bf31313c07` (2026-09-11) | Adds 12 language choices and bundled offline gloss tables; describes the glosses as translations of English curriculum | Translation source/tool, human review, per-language provenance, license and quality evidence |
| `Oxford.kt`, `Genki.kt`, `Jfz.kt` | `faab6e5df024b2b836daee489f1f9de2e3cafb83` (2026-08-27) | “Genki 1 + JFZ vocab & grammar … Oxford 5000 with Hindi” | Exact source edition/files, permissions, whether each item is independently authored or derived |
| Later expansions of embedded lessons | `022fc6406584b25c3140e4d87917601569455aa2` (2026-09-02) | Expands lessons to 40+ words and enriches grammar rules | Item-level source and originality evidence |

The commit messages provide provenance clues, but they do not contain adequate source URLs, license notices, or permission evidence for the data.

## Runtime inventory facts

The current GIYO checkout contains the same asset paths and loaders described in `CONTENT_INVENTORY.md`. The app directly reads the TSV files from Android assets. Existing loaders should remain intact until a migration is tested.

A quick static inspection of the current asset contents also found:
- `gloss_ar.tsv` starts with the literal first row `#NAME?\t#اسم؟`. This is a data-quality anomaly. It has not been removed or rewritten because its origin and intended header semantics are unknown.
- `ja_en.tsv` has a four-column header: `ja, en, pos, common`, while subsequent rows may contain a fifth gloss field. This schema/header mismatch must be resolved before normalization.
- `verbs.tsv` contains 4,432 lines including a trailing blank line; its origin and license remain unknown.
- `kanji.tsv` contains 2,136 lines and no header row; source schema and license remain unknown.

These observations are structural, not legal or linguistic validation.

## Decisions

1. Preserve all inherited assets and embedded lessons in the development branch for now; do not silently delete user-visible learning functionality.
2. Do not claim the inherited content is cleared for commercial/public redistribution based only on the upstream repository's MIT badge.
3. Keep textbook-labelled modules and Oxford-labelled material blocked from a production content release until evidence supports the intended use.
4. Prefer replacing blocked course content with an independently authored GIYO syllabus mapped to public learning outcomes (for example CEFR descriptors and JLPT levels), not by copying textbook sequencing, explanations, exercises, or distinctive examples.
5. For Japanese dictionary/kanji, evaluate exact releases of JMdict/KANJIDIC2 and OpenJLPT as separate candidate sources. Import only after pinning source release/commit, reading the data license, adding required attribution and ShareAlike notices, and validating the transformed data.
6. Treat each gloss language as its own dataset; do not infer the same source or quality level across all languages.
7. Do not fix the Arabic `#NAME?` row by guessing. Trace the export/source and validate the intended header before changing the file.
8. Add source-level checksums and row-level quality reports to the eventual pack manifest; the current example manifest is intentionally blocked.

## Required evidence to clear a content family

- Exact upstream source URL and immutable release tag/commit.
- The license text that applies to the data itself (not only the repository code).
- Required attribution and modification notices.
- Explicit permission for the intended distribution mode, including commercial distribution if relevant.
- Reproducible transformation script and source checksum.
- Record-count, encoding, duplicate, malformed-row, and language-quality report.
- A migration/parity test proving existing learning screens still work.

## Primary references

- Upstream repository: https://github.com/codegeasse1/kotoba-learn
- Upstream dictionary commit: https://github.com/codegeasse1/kotoba-learn/commit/3f4a7a2267525ee5ea4936cf27c0053d6950def7
- Upstream kanji commit: https://github.com/codegeasse1/kotoba-learn/commit/59a99ed5650d27f23098de43ee606902466d86e5
- Upstream course-content commit: https://github.com/codegeasse1/kotoba-learn/commit/faab6e5df024b2b836daee489f1f9de2e3cafb83
- Upstream gloss-table commit: https://github.com/codegeasse1/kotoba-learn/commit/ebabc6c0e9f185e7dd123264bf88d6bf31313c07
- GIYO content inventory: [CONTENT_INVENTORY.md](CONTENT_INVENTORY.md)
- GIYO content license audit: [CONTENT_LICENSE_AUDIT.md](CONTENT_LICENSE_AUDIT.md)
