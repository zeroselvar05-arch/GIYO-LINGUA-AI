# Canonical Content Record Model

Status: implementation contract, not a claim that current legacy datasets have been migrated.

## Separation of concerns

- `manifest.json` describes the pack: source release, license evidence, attribution, distribution permission, quality gate, and payload checksum.
- Each payload row describes one learning record and uses the JSON Schema in `content-record.schema.json`.
- A record's stable `id` is unique within its pack. The pair `(packId, recordId)` is the durable external key.
- `sourceEntryId` preserves the upstream identifier where one exists. Never replace it with a generated ID when the source has a stable key.
- Audio and image files are referenced by asset IDs. Their own source and license must be recorded separately; an open text-data license does not license accompanying audio.

## Record families

| Type | Core fields | GIYO use |
|---|---|---|
| `vocabulary` | term, reading, meaning, part of speech, examples | Word learning, dictionary, review |
| `kanji` | character, meanings, on/kun readings, grade/JLPT metadata | Kanji study and lookup |
| `grammar` | pattern, explanation, formation, prerequisites, examples | Grammar lessons and prerequisite graph |
| `sentence` | text, reading, translation, difficulty, audio reference | Reading and listening |
| `dictionary` | headword, reading, parts of speech, senses | Dictionary lookup |

## JSONL rules

1. UTF-8, one complete JSON object per non-empty line.
2. No comments, trailing commas, or multi-line objects.
3. IDs must be stable across revisions of the same source entry.
4. Duplicate IDs within a pack fail validation; do not silently keep first/last.
5. Unknown optional fields may be preserved by tooling, but the app must ignore fields it does not understand.
6. Required fields must be non-empty. Empty translations/readings are omitted rather than represented by misleading placeholders.
7. Preserve original orthography and punctuation. Do not normalize Japanese text in a way that loses source distinctions.
8. Every record inherits pack provenance. Mixed-source packs are prohibited unless per-record source and license evidence is represented explicitly.

## Compatibility and migration

- Existing TSV assets and embedded Kotlin collections remain untouched during this contract rollout.
- Legacy adapters must preserve current row order and field interpretation until parity tests exist.
- `ja_en.tsv` is known to have a four-column header while some rows may contain a fifth gloss column. Its adapter must tolerate the optional fifth column and report malformed rows; it must not silently reinterpret columns.
- The current Arabic gloss asset has a malformed first row (`#NAME?\t#اسم؟`). Keep that issue in the inventory and handle it with a targeted fixture test rather than deleting the row without provenance.
- A canonical pack is not considered production-ready until it passes schema validation, duplicate-ID checks, checksum verification, language-specific checks, and a source/license review.

## Initial acceptance tests

- one valid record for each of the five families;
- missing ID, type, language, or family-required fields;
- duplicate IDs;
- malformed JSONL lines and invalid UTF-8;
- Japanese records preserving kanji/kana and optional reading;
- unknown optional fields;
- audio references without a separately licensed asset record;
- pack manifest blocked, conditional, or review-required status;
- stable IDs across a source refresh.

## Licensing boundary

A schema-valid record is not automatically redistributable. The manifest must independently pass the registry's approved-license gate. The schema does not infer or grant rights.
